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
 static final List<String> FIELDS=List.of("title","itinerary","lookingFor","contentLanguage","dateMode","dateFrom","dateTo","durationDays","budgetMin","budgetMax","styles","locations","photos");
 public record Preview(UUID revision,int baseVersion,JsonNode current,JsonNode proposed){}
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
  return p==null?null:new Preview(p.revision,p.baseVersion,snapshot(t),changes(p));
 }
 @Transactional public void decide(User user,UUID tripId,UUID revision,String action){
  Trip t=applications.locked(tripId);applications.open(t);applications.active(user.id);
  TripProposal p=TripProposal.findById(tripId);
  if(p==null || !p.revision.equals(revision) || p.baseVersion!=t.version)throw new AuthProblem(409,"TRIP_VERSION_CONFLICT");
  if(action.equals("cancel")){
   if(!t.organizerId.equals(user.id))throw new AuthProblem(403,"CONTACT_FORBIDDEN");
  }else{
   var em=Trip.getEntityManager();
   int count=em.createNativeQuery("UPDATE {h-schema}trip_votes SET approved=true WHERE revision=:revision AND voter=:voter")
    .setParameter("revision",revision).setParameter("voter",user.id).executeUpdate();
   if(count==0)throw new AuthProblem(403,"CONTACT_FORBIDDEN");
   if(action.equals("approve")){
    long pending=((Number)em.createNativeQuery("SELECT count(*) FROM {h-schema}trip_votes WHERE revision=:revision AND NOT approved").setParameter("revision",revision).getSingleResult()).longValue();
    if(pending>0)return;
    t.photos=p.photos;trips.content(t,changes(p));trips.complete(t,false);t.updatedAt=java.time.Instant.now();
   }
  }
  p.delete();
 }
}
