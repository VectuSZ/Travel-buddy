package pl.travelbuddy.moderation;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.persistence.LockModeType;
import com.fasterxml.jackson.databind.JsonNode;
import pl.travelbuddy.*;
import pl.travelbuddy.auth.*;
import pl.travelbuddy.profiles.*;
import java.util.*;
import java.time.*;
@ApplicationScoped
public class ModerationService {
 @Inject ReportChallenge challenge;
 @Inject jakarta.enterprise.event.Event<ModerationMail.Notice> notifications;
 @Inject jakarta.validation.Validator validator;
 public record Email(@jakarta.validation.constraints.Email String value){}
 // Reporter fields are admin-only (UWAGA 7): this record is returned exclusively by /api/v1/admin/** (private, no-store).
 public record Reporter(String kind,UUID userId,String name,String email){}
 public record View(UUID id,UUID targetTripId,UUID targetUserId,String targetUrl,String targetLabel,String targetContent,String targetStatus,String category,String description,String status,String resolutionReason,Instant createdAt,Reporter reporter,Organizer removedTripOrganizer){}
 // Only for a trip its organizer deleted (V27): the link to the trip is dead, so the panel shows whose it was.
 public record Organizer(UUID userId,String name){}
 public void admin(User user){User fresh=User.findById(user.id);if(fresh==null||!"ACTIVE".equals(fresh.status)||!"ADMIN".equals(fresh.role))throw new AuthProblem(403,"ADMIN_REQUIRED");}
 void fields(JsonNode n,Set<String> allowed){if(n==null||!n.isObject())bad();n.fieldNames().forEachRemaining(k->{if(!allowed.contains(k))bad();});}
 void bad(){throw new AuthProblem(400,"INVALID_REPORT");}
 String text(JsonNode n,String key,int max,boolean required){var v=n.get(key);if(v==null||v.isNull()){if(required)bad();return null;}if(!v.isTextual())bad();String s=v.textValue().strip();if(s.length()>max||s.contains("<")||s.contains(">")||required&&s.isEmpty())bad();return s.isEmpty()?null:s;}
 UUID uuid(JsonNode n,String key){String s=text(n,key,36,false);try{return s==null?null:UUID.fromString(s);}catch(IllegalArgumentException e){bad();return null;}}
 @Transactional public UUID report(User user,JsonNode n){
  fields(n,Set.of("targetTripId","targetUserId","targetUrl","category","description","goodFaith","reporterName","reporterEmail","token"));
  UUID trip=uuid(n,"targetTripId"),target=uuid(n,"targetUserId");
  if((trip==null)==(target==null))bad();
  if(trip!=null){Trip t=Trip.findById(trip);if(t==null||"DRAFT".equals(t.status)||!"VISIBLE".equals(t.moderationStatus))throw new AuthProblem(404,"TARGET_NOT_FOUND");User owner=User.findById(t.organizerId);if(owner==null||!"ACTIVE".equals(owner.status))throw new AuthProblem(404,"TARGET_NOT_FOUND");}
  if(target!=null){User u=User.findById(target);if(u==null||!"ACTIVE".equals(u.status)||TravelerProfile.findById(target)==null)throw new AuthProblem(404,"TARGET_NOT_FOUND");
   // UWAGA 12: moderator accounts are marked publicly on the profile and cannot be reported.
   if("ADMIN".equals(u.role))throw new AuthProblem(403,"REPORT_TARGET_FORBIDDEN");}
  String url=text(n,"targetUrl",500,true);
  // Store only internal routes to the asserted target, never arbitrary URLs or query secrets.
  String targetId=(trip!=null?trip:target).toString();
  if(!url.matches(trip!=null?"^/(?:en/trips|trips|pl/wyprawy)/"+targetId+"(?:/[a-z0-9-]+)?$":"^/(?:en/)?profiles/"+targetId+"$"))bad();
  String category=text(n,"category",32,true);
  if(!Set.of("SPAM","HARASSMENT","FRAUD","UNSAFE","OTHER").contains(category))bad();
  String description=text(n,"description",4000,true);
  if(!n.path("goodFaith").isBoolean()||!n.path("goodFaith").booleanValue())bad();
  String name=user==null?text(n,"reporterName",120,true):null;
  String email=user==null?text(n,"reporterEmail",254,true):null;
  if(email!=null&&!validator.validate(new Email(email)).isEmpty())bad();
  challenge.verify(text(n,"token",2048,true));
  // The organizer may be deleting the trip right now: wait for that, so the report never points at nothing.
  if(trip!=null&&Trip.getEntityManager().createNativeQuery("SELECT id FROM {h-schema}trips WHERE id=:id FOR KEY SHARE").setParameter("id",trip).getResultList().isEmpty())throw new AuthProblem(404,"TARGET_NOT_FOUND");
  Report r=new Report();r.id=UUID.randomUUID();r.reporterId=user==null?null:user.id;r.reporterName=name;r.reporterEmail=email;r.targetTripId=trip;r.targetUserId=target;r.targetUrl=url;r.category=category;r.description=description;r.goodFaith=true;r.status="OPEN";r.createdAt=r.updatedAt=Instant.now();r.persist();return r.id;
 }
 View view(Report r){
  String label="",content="",status="";Organizer organizer=null;
  if(r.targetTripId!=null){Trip t=Trip.findById(r.targetTripId);if(t!=null){label=t.title;content=t.itinerary;status=t.moderationStatus;}}
  else if(r.removedTripId!=null){RemovedTrip t=RemovedTrip.findById(r.removedTripId);TravelerProfile p=TravelerProfile.findById(t.organizerId);label=t.title;content=t.content;status="REMOVED";organizer=new Organizer(t.organizerId,p==null?null:p.displayName);}
  else if(r.targetUserId!=null){TravelerProfile p=TravelerProfile.findById(r.targetUserId);User u=User.findById(r.targetUserId);if(p!=null){label=p.displayName;content=p.bio;}if(u!=null)status=u.status;}
  return new View(r.id,r.targetTripId,r.targetUserId,r.targetUrl,label,content,status,r.category,r.description,r.status,r.resolutionReason,r.createdAt,reporter(r),organizer);
 }
 Reporter reporter(Report r){
  if(r.reporterId!=null){TravelerProfile p=TravelerProfile.findById(r.reporterId);return new Reporter("USER",r.reporterId,p==null?null:p.displayName,null);}
  if(r.reporterName!=null||r.reporterEmail!=null)return new Reporter("GUEST",null,r.reporterName,r.reporterEmail);
  return new Reporter("NONE",null,null,null);
 }
 public List<View> list(User u,String status){return list(u,"ALL",status,"ALL");}
 // type: TRIP|USER|ALL; status: report status or ALL; target: current state of the target (UWAGA 3, 6, 8).
 // Reports whose target was removed (no ids left) appear in both tabs, only under target=ALL; a trip deleted by its organizer stays under trips.
 @Transactional public List<View> list(User u,String type,String status,String target){
  admin(u);
  if(!Set.of("TRIP","USER","ALL").contains(type)||!Set.of("OPEN","RESOLVED","DISMISSED","ALL").contains(status))bad();
  Set<String> states=switch(type){case "TRIP"->Set.of("ALL","VISIBLE","HIDDEN");case "USER"->Set.of("ALL","ACTIVE","BLOCKED");default->Set.of("ALL");};
  if(!states.contains(target))bad();
  List<Report> rows=status.equals("ALL")?Report.<Report>find("order by createdAt,id").list():Report.<Report>find("status = ?1 order by createdAt,id",status).list();
  return rows.stream()
   .filter(r->type.equals("ALL")||(r.targetTripId==null&&r.targetUserId==null&&r.removedTripId==null)||(type.equals("TRIP")?r.targetTripId!=null||r.removedTripId!=null:r.targetUserId!=null))
   .map(this::view)
   .filter(v->target.equals("ALL")||target.equals(v.targetStatus()))
   .toList();
 }
 ModerationAction audit(User u,UUID report,UUID trip,UUID target,String action,String reason){ModerationAction a=new ModerationAction();a.id=UUID.randomUUID();a.adminId=u.id;a.reportId=report;a.targetTripId=trip;a.targetUserId=target;a.action=action;a.reason=reason;a.createdAt=Instant.now();a.persist();return a;}
 @Transactional public View resolve(User u,UUID id,JsonNode n){
  admin(u);fields(n,Set.of("status","reason"));String status=text(n,"status",16,true),reason=text(n,"reason",4000,true);
  if(!Set.of("RESOLVED","DISMISSED").contains(status))bad();
  // Same order as deleting the trip: trip first, then its reports.
  Trip.getEntityManager().createNativeQuery("SELECT t.id FROM {h-schema}trips t JOIN {h-schema}reports r ON r.target_trip_id=t.id WHERE r.id=:id FOR KEY SHARE OF t").setParameter("id",id).getResultList();
  Report r=Report.findById(id,LockModeType.PESSIMISTIC_WRITE);if(r==null)throw new AuthProblem(404,"REPORT_NOT_FOUND");
  if(!"OPEN".equals(r.status))throw new AuthProblem(409,"REPORT_STATE");
  r.status=status;r.resolvedBy=u.id;r.resolutionReason=reason;r.resolvedAt=r.updatedAt=Instant.now();audit(u,id,r.targetTripId,r.targetUserId,status,reason).removedTripId=r.removedTripId;
  User reporter=r.reporterId==null?null:User.findById(r.reporterId);
  String email=reporter==null?r.reporterEmail:reporter.email;
  if(email!=null)notifications.fire(new ModerationMail.Notice(email,reporter!=null&&"en".equals(reporter.uiLocale),status,reason));
  return view(r);
 }
  // UWAGA 9: a blocked participant stops counting in seats, votes, contacts and lists of every trip.
 // Lock order: target user, then trips by id (ApplicationService.decide also locks users before the trip).
 // ACCEPTED -> REMOVED fires the V20 trigger, which invalidates the running proposal and notifies the group.
 // PENDING -> REMOVED as well, so the application disappears from the organizer panel. Unblocking restores nothing.
 void lockMemberTrips(UUID userId){
  List<UUID> affected=Trip.getEntityManager().createNativeQuery("SELECT DISTINCT trip_id FROM {h-schema}applications WHERE applicant_id=:user AND status IN ('PENDING','ACCEPTED') ORDER BY trip_id",UUID.class).setParameter("user",userId).getResultList();
  for(UUID trip:affected)Trip.findById(trip,LockModeType.PESSIMISTIC_WRITE);
 }
 void endMemberships(UUID userId){
  Instant now=Instant.now();
  TripApplication.update("status='REMOVED', retryAllowed=true, decidedAt=?1, updatedAt=?1 where applicantId=?2 and status in ('PENDING','ACCEPTED')",now,userId);
 }
 @Transactional public void act(User u,UUID id,String action,JsonNode n){
  admin(u);fields(n,Set.of("reason"));String reason=text(n,"reason",4000,true);
  if(Set.of("hide","unhide").contains(action)){
   Trip t=Trip.findById(id,LockModeType.PESSIMISTIC_WRITE);if(t==null)throw new AuthProblem(404,"TARGET_NOT_FOUND");
   // UWAGA 4: only a real state change is allowed; no audit entry or e-mail otherwise.
   if(!t.moderationStatus.equals(action.equals("hide")?"VISIBLE":"HIDDEN"))throw new AuthProblem(409,"TARGET_STATE");
   t.moderationStatus=action.equals("hide")?"HIDDEN":"VISIBLE";t.updatedAt=Instant.now();audit(u,null,id,null,action.toUpperCase(Locale.ROOT),reason);
   User owner=User.findById(t.organizerId);
   if(owner!=null)notifications.fire(new ModerationMail.Notice(owner.email,"en".equals(owner.uiLocale),action,reason));
  }else{
   if(id.equals(u.id))throw new AuthProblem(409,"SELF_MODERATION");
   // FOR NO KEY UPDATE: a concurrent vote may insert notifications referencing this user (FK key share) while holding the trip lock.
   var em=User.getEntityManager();
   if(em.createNativeQuery("SELECT id FROM {h-schema}users WHERE id=:id FOR NO KEY UPDATE").setParameter("id",id).getResultList().isEmpty())throw new AuthProblem(404,"TARGET_NOT_FOUND");
   User target=User.findById(id);em.refresh(target);
   if("DELETION_PENDING".equals(target.status))throw new AuthProblem(409,"ACCOUNT_STATE");
   if(!target.status.equals(action.equals("block")?"ACTIVE":"BLOCKED"))throw new AuthProblem(409,"TARGET_STATE");
   // Trips are locked before the status changes: the status update fires the V21 trigger, which touches proposals.
   if(action.equals("block"))lockMemberTrips(id);
   target.status=action.equals("block")?"BLOCKED":"ACTIVE";target.updatedAt=Instant.now();
   if(action.equals("block")){Session.delete("user.id",id);endMemberships(id);}
   audit(u,null,null,id,action.toUpperCase(Locale.ROOT),reason);
   notifications.fire(new ModerationMail.Notice(target.email,"en".equals(target.uiLocale),action,reason));
  }
 }
}
