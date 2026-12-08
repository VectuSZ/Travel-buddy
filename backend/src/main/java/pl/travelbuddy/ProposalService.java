package pl.travelbuddy;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import pl.travelbuddy.auth.*;
import java.util.*;

@ApplicationScoped
public class ProposalService {
 @Inject ObjectMapper mapper;
 @Inject TripService trips;
 @Inject ApplicationService applications;
 static final List<String> FIELDS=List.of("title","itinerary","lookingFor","contentLanguage","dateMode","dateFrom","dateTo","durationDays","budgetMin","budgetMax","styles","locations","photos","targetPeople");
 public record Voter(String name,boolean approved){}
 public record Preview(UUID revision,int baseVersion,JsonNode current,JsonNode proposed,boolean voted,List<Voter> voters){}
 ObjectNode snapshot(Trip t){
  ObjectNode data=mapper.valueToTree(TripView.of(t,null));
  return data.retain(FIELDS);
 }
 private JsonNode changes(TripProposal proposal){
  try{return mapper.readTree(proposal.changes);}catch(java.io.IOException e){throw new IllegalStateException(e);}
 }
 void propose(Trip trip,ObjectNode submitted,TripProposal previous){
  var before=snapshot(trip);
  ObjectNode next=before.deepCopy();
  for(String key:FIELDS)if(submitted.has(key))next.set(key,submitted.get(key));
  if(next.equals(before))return;
  // Validate using the same domain rules, on a draft visible only inside this transaction.
  Trip draft=new Trip();draft.id=UUID.randomUUID();draft.organizerId=trip.organizerId;
  draft.status="DRAFT";draft.moderationStatus="VISIBLE";draft.currency=trip.currency;
  draft.createdAt=draft.updatedAt=java.time.Instant.now();
  draft.targetPeople=trip.targetPeople;
  draft.styles=trip.styles; // keeps archived style codes (D5) valid in proposals
  draft.persist();
  UUID[] availablePhotos=previous==null?trip.photos:java.util.stream.Stream.concat(
   Arrays.stream(trip.photos),Arrays.stream(previous.photos)).distinct().toArray(UUID[]::new);
  trips.content(draft,next,availablePhotos);trips.complete(draft,false);
  ObjectNode normalized=snapshot(draft);UUID[] photos=draft.photos;
  TripLocation.delete("tripId",draft.id);draft.delete();
  if(normalized.equals(before))return;
  trip.updatedAt=java.time.Instant.now();Trip.getEntityManager().flush();
  TripProposal.delete("tripId",trip.id);
  if(previous!=null && Trip.getEntityManager().contains(previous))Trip.getEntityManager().detach(previous);
  TripProposal proposal=new TripProposal();proposal.tripId=trip.id;proposal.revision=UUID.randomUUID();proposal.baseVersion=trip.version;
  proposal.changes=normalized.toString();proposal.photos=photos;proposal.persistAndFlush();
  Trip.getEntityManager().createNativeQuery("INSERT INTO {h-schema}trip_votes(revision,voter) SELECT :revision,applicant_id FROM {h-schema}applications WHERE trip_id=:trip AND status='ACCEPTED'")
   .setParameter("revision",proposal.revision).setParameter("trip",trip.id).executeUpdate();
 }
 @Transactional public Preview read(User user,UUID id){
  Trip t=applications.locked(id);applications.active(user.id);
  if(!t.organizerId.equals(user.id)){
   applications.visible(t);
   if(TripApplication.count("tripId=?1 and applicantId=?2 and status='ACCEPTED'",id,user.id)==0)throw new AuthProblem(403,"CONTACT_FORBIDDEN");
  }
  TripProposal p=TripProposal.findById(id);
  if(p==null)return null;
  List<Object[]> rows=Trip.getEntityManager().createNativeQuery("""
    SELECT v.voter,profile.display_name,v.approved FROM {h-schema}trip_votes v
    JOIN {h-schema}traveler_profiles profile ON profile.user_id=v.voter
    WHERE revision=:revision ORDER BY profile.display_name,v.voter
    """,Object[].class).setParameter("revision",p.revision).getResultList();
  boolean voted=rows.stream().anyMatch(row->user.id.equals(row[0]) && Boolean.TRUE.equals(row[2]));
  var voters=t.organizerId.equals(user.id)?rows.stream().map(row->new Voter((String)row[1],(boolean)row[2])).toList():List.<Voter>of();
  return new Preview(p.revision,p.baseVersion,snapshot(t),changes(p),voted,voters);
 }
 @Transactional public void decide(User user,UUID tripId,UUID revision,String action){
  Trip t=applications.locked(tripId);applications.open(t);applications.active(user.id);
  TripProposal p=TripProposal.findById(tripId);
  if(p==null || !p.revision.equals(revision) || p.baseVersion!=t.version)throw new AuthProblem(409,"TRIP_VERSION_CONFLICT");
  if(action.equals("cancel")){
   if(!t.organizerId.equals(user.id))throw new AuthProblem(403,"CONTACT_FORBIDDEN");
  }else{
   var em=Trip.getEntityManager();
   int count=em.createNativeQuery("UPDATE {h-schema}trip_votes SET approved=true WHERE revision=:revision AND voter=:voter AND NOT approved")
    .setParameter("revision",revision).setParameter("voter",user.id).executeUpdate();
   if(count==0)throw new AuthProblem(403,"CONTACT_FORBIDDEN");
   em.createNativeQuery("INSERT INTO {h-schema}trip_vote_history(revision,trip_id,voter,decision,decided_at) VALUES (:revision,:trip,:voter,:decision,now())")
    .setParameter("revision",revision).setParameter("trip",tripId).setParameter("voter",user.id).setParameter("decision",action).executeUpdate();
   if(action.equals("approve")){
    long pending=((Number)em.createNativeQuery("SELECT count(*) FROM {h-schema}trip_votes WHERE revision=:revision AND NOT approved").setParameter("revision",revision).getSingleResult()).longValue();
    if(pending>0)return;
    t.photos=p.photos;trips.content(t,changes(p));trips.complete(t,false);t.updatedAt=java.time.Instant.now();
   }
  }
  p.outcome=switch(action){case "approve"->"approved";case "decline"->"declined";default->"cancelled";};
  Trip.getEntityManager().flush();
  p.delete();
 }
}
