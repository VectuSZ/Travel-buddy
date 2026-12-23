package pl.travelbuddy;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import pl.travelbuddy.auth.*;
import pl.travelbuddy.moderation.*;
import pl.travelbuddy.profiles.*;
import java.time.*;
import java.util.*;
@ApplicationScoped
public class TripService {
 @Inject ProposalService proposals;
 @Inject PhotoStore photoStore;
 @Inject ProfileService profiles;
 @Inject EmailVerification verification;
 @Inject ApplicationNotices notices;
 @org.eclipse.microprofile.config.inject.ConfigProperty(name="trips.publish-per-day",defaultValue="3") int perDay;
 @org.eclipse.microprofile.config.inject.ConfigProperty(name="trips.max-open",defaultValue="5") int maxOpen;
 static void bad(String field) { throw new AuthProblem(400,"INVALID_"+field); }
 void fields(JsonNode n, Set<String> keys) {
  if(n==null || !n.isObject()) bad("INPUT");
  n.fieldNames().forEachRemaining(k->{if(!keys.contains(k))bad("INPUT");});
 }
 void lock(User u) {
  User current=User.findById(u.id,LockModeType.PESSIMISTIC_WRITE);
  if(current!=null) User.getEntityManager().refresh(current);
  if(current==null || !"ACTIVE".equals(current.status)) throw new AuthProblem(401,"UNAUTHENTICATED");
 }
 Trip own(User u, UUID id) {
  Trip t=Trip.findById(id,LockModeType.PESSIMISTIC_WRITE);
  if(t==null || !u.id.equals(t.organizerId)) throw new AuthProblem(404,"TRIP_NOT_FOUND");
  return t;
 }
 public TripView view(Trip t) {
  TravelerProfile p=TravelerProfile.findById(t.organizerId);
  return TripView.of(t,p==null?null:profiles.publicProfile(t.organizerId));
 }
 public record Owned(@com.fasterxml.jackson.annotation.JsonUnwrapped TripView trip,boolean receivedApplication,boolean hasParticipants,String role,UUID applicationId){}
 public List<Owned> mine(User u) {
  List<Owned> result=new ArrayList<>();
  for(Trip t:Trip.<Trip>list("organizerId = ?1 order by createdAt desc, id",u.id))
   result.add(new Owned(view(t),t.receivedApplication,hasParticipants(t.id),"ORGANIZER",null));
  for(TripApplication app:TripApplication.<TripApplication>list("applicantId=?1 and status='ACCEPTED' order by createdAt desc",u.id)){
   Trip t=Trip.findById(app.tripId);
   if("VISIBLE".equals(t.moderationStatus) && User.count("id=?1 and status='ACTIVE'",t.organizerId)>0)
    result.add(new Owned(view(t),true,true,"PARTICIPANT",app.id));
  }
  return result;
 }
 @Transactional public TripView mine(User u,UUID id) {return view(own(u,id));}
 void version(Trip t,JsonNode n) {
  if(!n.has("version") || !n.get("version").isIntegralNumber() || !n.get("version").canConvertToInt())bad("VERSION");
  if(t.version!=n.get("version").intValue())throw new AuthProblem(409,"TRIP_VERSION_CONFLICT");
 }
 String text(JsonNode n,int max,String key) {
  if(n==null || n.isNull())return null;
  if(!n.isTextual())bad(key);
  String s=n.textValue().strip();
  if(s.length()>max || s.contains("<") || s.contains(">"))bad(key);
  return s.isEmpty()?null:s;
 }
 void content(Trip t,JsonNode n) { content(t,n,t.photos); }
 void content(Trip t,JsonNode n,UUID[] availablePhotos) {
  fields(n,Set.of("version","title","itinerary","lookingFor","contentLanguage","dateMode","dateFrom","dateTo","durationDays","targetPeople","budgetMin","budgetMax","styles","locations","photos"));
  if(n.has("photos"))t.photos=photoStore.replace(n.get("photos"),availablePhotos,5);
  for(String key:List.of("title","itinerary","lookingFor","contentLanguage","dateMode")) if(n.has(key)) {
   int max=switch(key){case "title"->120;case "itinerary"->10000;case "lookingFor"->2000;case "contentLanguage"->35;default->16;};
   String value=text(n.get(key),max,key);
   switch(key){case "title"->t.title=value;case "itinerary"->t.itinerary=value;case "lookingFor"->t.lookingFor=value;case "contentLanguage"->t.contentLanguage=value;case "dateMode"->t.dateMode=value;}
  }
  for(String key:List.of("dateFrom","dateTo","durationDays","targetPeople","budgetMin","budgetMax")) if(n.has(key)) {
   JsonNode v=n.get(key);Object value=null;
   try {
    if(!v.isNull()) {
     if(key.startsWith("date")) {if(!v.isTextual())bad(key);value=LocalDate.parse(v.textValue());}
     else if(key.startsWith("budget")) {if(!v.isNumber())bad(key);var b=v.decimalValue();if(b.scale()>2 || b.signum()<=0 || b.compareTo(new java.math.BigDecimal("99999999.99"))>0)bad(key);value=b;}
     else {if(!v.isIntegralNumber() || !v.canConvertToInt() || v.intValue()<1 || v.intValue()>32767)bad(key);value=(short)v.intValue();}
    }
    switch(key){case "dateFrom"->t.dateFrom=(LocalDate)value;case "dateTo"->t.dateTo=(LocalDate)value;case "durationDays"->t.durationDays=(Short)value;case "targetPeople"->t.targetPeople=(Short)value;case "budgetMin"->t.budgetMin=(java.math.BigDecimal)value;case "budgetMax"->t.budgetMax=(java.math.BigDecimal)value;}
   }catch(java.time.format.DateTimeParseException e){bad(key);}
  }
  if(t.dateMode!=null && !Set.of("EXACT","FLEXIBLE").contains(t.dateMode))bad("DATE_MODE");
  if(t.contentLanguage!=null && !ProfileService.LANGUAGES.contains(t.contentLanguage))bad("CONTENT_LANGUAGE");
  if(t.targetPeople!=null && t.targetPeople<2)bad("TARGET_PEOPLE");
  if(t.dateFrom!=null && t.dateTo!=null && (t.dateFrom.isAfter(t.dateTo) || ("FLEXIBLE".equals(t.dateMode) && t.durationDays!=null && t.durationDays>java.time.temporal.ChronoUnit.DAYS.between(t.dateFrom,t.dateTo)+1)))bad("DATES");
  if(t.budgetMin!=null && t.budgetMax!=null && t.budgetMin.compareTo(t.budgetMax)>0)bad("BUDGET");
  if(n.has("styles")) {
   if(!n.get("styles").isArray() || n.get("styles").size()>4)bad("STYLES");
   List<String> styles=new ArrayList<>();for(JsonNode v:n.get("styles")){if(!v.isTextual() || !ProfileService.styles(t.styles).contains(v.textValue()))bad("STYLES");styles.add(v.textValue());}
   t.styles=styles.stream().distinct().toArray(String[]::new);
  }
  if(n.has("locations")) {
   JsonNode list=n.get("locations");if(!list.isArray() || list.size()>50)bad("LOCATIONS");
   TripLocation.delete("tripId",t.id);
   short position=0;
   for(JsonNode item:list) {
    fields(item,Set.of("countryCode","city"));String code=text(item.get("countryCode"),2,"COUNTRY");
    if(code==null || !Set.of(Locale.getISOCountries()).contains(code))bad("COUNTRY");
    TripLocation l=new TripLocation();l.id=UUID.randomUUID();l.tripId=t.id;l.position=position++;l.countryCode=code;l.city=text(item.get("city"),120,"CITY");l.persist();
   }
  }
 }
 void complete(Trip t,boolean publishing) {
  if(t.title==null || t.itinerary==null || t.lookingFor==null || t.contentLanguage==null || t.dateMode==null || t.dateFrom==null || t.dateTo==null || t.targetPeople==null || t.budgetMin==null || t.budgetMax==null || (publishing && (t.budgetMin.signum()<=0 || t.budgetMax.signum()<=0)) || t.styles.length==0 || ("FLEXIBLE".equals(t.dateMode)&&t.durationDays==null) || TripLocation.count("tripId",t.id)==0)bad("TRIP_INCOMPLETE");
 }
 void requireDraftContent(Trip t) {
  if(t.title==null && t.itinerary==null && t.lookingFor==null && t.contentLanguage==null && t.dateMode==null && t.dateFrom==null && t.dateTo==null && t.durationDays==null && t.targetPeople==null && t.budgetMin==null && t.budgetMax==null && t.styles.length==0 && t.photos.length==0 && TripLocation.count("tripId",t.id)==0)bad("EMPTY_DRAFT");
 }
 @Transactional public TripView create(User u,JsonNode n) {
  lock(u);Trip t=new Trip();t.id=UUID.randomUUID();t.organizerId=u.id;t.status="DRAFT";t.moderationStatus="VISIBLE";t.currency="PLN";t.createdAt=t.updatedAt=Instant.now();t.persist();
  content(t,n);
  requireDraftContent(t);
  Trip.getEntityManager().flush();return view(t);
 }
 @Transactional public TripView patch(User u,UUID id,JsonNode n) {
  lock(u);Trip t=own(u,id);version(t,n);if("CLOSED".equals(t.status))throw new AuthProblem(409,"TRIP_CLOSED");
  long occupied=1+TripApplication.count("tripId=?1 and status='ACCEPTED'",id);
  if(occupied>1){
   TripProposal previous=TripProposal.findById(id);
   var input=(com.fasterxml.jackson.databind.node.ObjectNode)n;
   var allowed=new HashSet<>(ProposalService.FIELDS);allowed.add("version");allowed.add("targetPeople");fields(input,allowed);
   if(input.has("targetPeople") && (!input.path("targetPeople").isIntegralNumber() || !input.path("targetPeople").canConvertToInt()))bad("TARGET_PEOPLE");
   if(input.has("targetPeople") && input.path("targetPeople").intValue()<t.targetPeople){
    var capacity=input.deepCopy().retain("targetPeople");content(t,capacity);
    if(t.targetPeople==null || t.targetPeople<occupied)throw new AuthProblem(409,"TRIP_FULL");
    TripProposal.delete("tripId",id);
    Trip.getEntityManager().flush();
   }
   proposals.propose(t,input,previous);return view(t);
  }
  content(t,n);
  if(t.targetPeople!=null && t.targetPeople<1+TripApplication.count("tripId = ?1 and status = 'ACCEPTED'",id))throw new AuthProblem(409,"TRIP_FULL");
  if("OPEN".equals(t.status))complete(t,false);else requireDraftContent(t);t.updatedAt=Instant.now();Trip.getEntityManager().flush();return view(t);
 }
 @Transactional public TripView transition(User u,UUID id,JsonNode n,boolean publish) {
  lock(u);fields(n,Set.of("version"));Trip t=own(u,id);version(t,n);
  if(!(publish?"DRAFT":"OPEN").equals(t.status))throw new AuthProblem(409,"TRIP_STATE_CONFLICT");
  if(publish) {
   verification.require(u);
   var me=profiles.me(u);
   if(!me.profileComplete() && !me.hasContact())bad("PROFILE_CONTACT_REQUIRED");
   if(!me.profileComplete())bad("PROFILE_REQUIRED");if(!me.hasContact())bad("CONTACT_REQUIRED");complete(t,true);
   // Deleted trips still count, so deleting does not give a publication back.
   Instant today=LocalDate.now(ZoneOffset.UTC).atStartOfDay().toInstant(ZoneOffset.UTC);
   if(Trip.count("organizerId = ?1 and publishedAt >= ?2",u.id,today)+RemovedTrip.count("organizerId = ?1 and publishedAt >= ?2",u.id,today)>=perDay || Trip.count("organizerId = ?1 and status = 'OPEN'",u.id)>=maxOpen)throw new AuthProblem(429,"TRIP_PUBLICATION_LIMIT");
   t.status="OPEN";t.publishedAt=Instant.now();
  } else {close(t,Instant.now());}
  t.updatedAt=Instant.now();Trip.getEntityManager().flush();return view(t);
 }
 @Transactional public TripView unpublish(User u,UUID id,JsonNode n) {
  lock(u); fields(n,Set.of("version")); Trip t=own(u,id); version(t,n);
  if(!"OPEN".equals(t.status))throw new AuthProblem(409,"TRIP_STATE_CONFLICT");
  if(t.receivedApplication || TripApplication.count("tripId",id)>0)throw new AuthProblem(409,"TRIP_HAS_APPLICATIONS");
  t.status="DRAFT"; t.updatedAt=Instant.now(); Trip.getEntityManager().flush(); return view(t);
 }
 boolean hasParticipants(UUID id) {return TripApplication.count("tripId = ?1 and status = 'ACCEPTED'",id)>0;}
 /** Stage B2 (D-2): allowed until somebody is accepted; pending applicants learn about it by e-mail only. */
 @Transactional public void delete(User u,UUID id) {
  lock(u);
  // FOR UPDATE (own() takes a weaker lock) also keeps out a report being filed right now: it either gets into the trace below or finds no trip.
  var em=Trip.getEntityManager();
  if(em.createNativeQuery("SELECT id FROM {h-schema}trips WHERE id = :id FOR UPDATE").setParameter("id",id).getResultList().isEmpty())throw new AuthProblem(404,"TRIP_NOT_FOUND");
  Trip t=own(u,id);
  if(hasParticipants(id))throw new AuthProblem(409,"TRIP_HAS_PARTICIPANTS");
  for(TripApplication pending:TripApplication.<TripApplication>list("tripId = ?1 and status = 'PENDING' order by createdAt",id))notices.tripDeleted(t,pending.applicantId);
  keepTrace(t);
  // Locations, proposals, votes and bell entries go with the trip (FK); PhotoStore removes unused files.
  TripApplication.delete("tripId",id);t.delete();em.flush();
 }
 private void keepTrace(Trip t) {
  boolean moderated=Report.count("targetTripId",t.id)+ModerationAction.count("targetTripId",t.id)>0;
  if(!moderated && (t.publishedAt==null || t.publishedAt.isBefore(LocalDate.now(ZoneOffset.UTC).atStartOfDay().toInstant(ZoneOffset.UTC))))return;
  RemovedTrip trace=new RemovedTrip();trace.tripId=t.id;trace.organizerId=t.organizerId;trace.publishedAt=t.publishedAt;trace.removedAt=Instant.now();
  if(moderated){
   trace.title=t.title;
   trace.content=java.util.stream.Stream.of(t.itinerary,t.lookingFor).filter(Objects::nonNull).collect(java.util.stream.Collectors.joining("\n\n"));
  }
  trace.persistAndFlush();
  Report.update("removedTripId = ?1 where targetTripId = ?1",t.id);
  ModerationAction.update("removedTripId = ?1 where targetTripId = ?1",t.id);
 }
 @Transactional(Transactional.TxType.MANDATORY) public void close(Trip t,Instant now) {
  TripProposal.delete("tripId",t.id);
  t.status="CLOSED";t.closedAt=now;t.updatedAt=now;
  List<TripApplication> pending=TripApplication.list("tripId = ?1 and status = 'PENDING' order by createdAt",t.id);
  TripApplication.update("status = 'REJECTED', decidedAt = ?1, updatedAt = ?1 where tripId = ?2 and status = 'PENDING'",now,t.id);
  for(TripApplication a:pending)notices.record(ApplicationNotices.Kind.CLOSED,t,a.applicantId,a.id);
 }
}
