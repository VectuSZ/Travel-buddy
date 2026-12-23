package pl.travelbuddy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import pl.travelbuddy.auth.*;
import pl.travelbuddy.profiles.*;
import java.util.*;
import java.time.*;
@ApplicationScoped
public class ApplicationService {
 @Inject ProfileService profiles;
 @Inject EmailVerification verification;
 @Inject ApplicationNotices notices;
 public record View(UUID id,UUID tripId,String tripTitle,UUID organizerId,UUID applicantId,String displayName,String message,String status,String tripStatus,boolean retryAllowed){}
 void fail(int code,String message){throw new AuthProblem(code,message);}
 public Trip locked(UUID id){Trip t=Trip.findById(id,LockModeType.PESSIMISTIC_WRITE);if(t==null)fail(404,"TRIP_NOT_FOUND");return t;}
 void active(UUID id){User u=User.findById(id);if(u==null||!"ACTIVE".equals(u.status))fail(404,"TRIP_NOT_FOUND");}
 void visible(Trip t){if(!"VISIBLE".equals(t.moderationStatus)||"DRAFT".equals(t.status))fail(404,"TRIP_NOT_FOUND");active(t.organizerId);}
 void open(Trip t){visible(t);if(!"OPEN".equals(t.status))fail(409,"TRIP_CLOSED");}
 long accepted(UUID id){return TripApplication.count("tripId = ?1 and status = 'ACCEPTED'",id);}
 long remainingPlaces(Trip t){return Math.max(0,t.targetPeople-1-accepted(t.id));}
 void space(Trip t){if(remainingPlaces(t)==0)fail(409,"TRIP_FULL");}
 View view(TripApplication a){Trip t=Trip.findById(a.tripId);TravelerProfile p=TravelerProfile.findById(a.applicantId);return new View(a.id,a.tripId,t.title,t.organizerId,a.applicantId,p==null?"":p.displayName,a.message,a.status,t.status,a.retryAllowed);}
 @Transactional public View apply(User u,UUID id,com.fasterxml.jackson.databind.JsonNode input){
  User applicant=User.findById(u.id,LockModeType.PESSIMISTIC_WRITE);
  if(applicant==null)fail(401,"UNAUTHENTICATED");
  User.getEntityManager().refresh(applicant);
  Trip t=locked(id);active(u.id);open(t);
  if(t.organizerId.equals(u.id))fail(409,"OWN_TRIP");
  verification.require(applicant);
  if(input==null||!input.isObject()||(input.size()!=1 && !(input.size()==2 && input.path("groupConsent").isBoolean()))||!input.has("message")||!input.get("message").isTextual())fail(400,"INVALID_MESSAGE");
  String message=input.get("message").textValue().strip();if(message.isEmpty()||message.length()>2000||message.contains("<")||message.contains(">"))fail(400,"INVALID_MESSAGE");
  if(!profiles.me(u).readyToParticipate())fail(400,"PROFILE_CONTACT_REQUIRED");
  if(TripApplication.count("tripId = ?1 and applicantId = ?2 and retryAllowed = false",id,u.id)>0)fail(409,"ALREADY_APPLIED");
  space(t);
  if(TripApplication.count("applicantId = ?1 and createdAt >= ?2",u.id,LocalDate.now(ZoneOffset.UTC).atStartOfDay().toInstant(ZoneOffset.UTC))>=20)fail(429,"APPLICATION_LIMIT");
  TripApplication a=new TripApplication();a.id=UUID.randomUUID();a.tripId=id;a.applicantId=u.id;a.groupConsent=input.path("groupConsent").asBoolean(false);a.message=message;a.status="PENDING";a.createdAt=a.updatedAt=Instant.now();a.persist();t.receivedApplication=true;
  notices.record(ApplicationNotices.Kind.RECEIVED,t,t.organizerId,a.id);return view(a);
 }
 @Transactional public List<View> mine(User u){return TripApplication.<TripApplication>list("applicantId = ?1 order by createdAt desc",u.id).stream().map(this::view).toList();}
 @Transactional public List<View> incoming(User u,UUID id){Trip t=Trip.findById(id);if(t==null||!u.id.equals(t.organizerId))fail(404,"TRIP_NOT_FOUND");return TripApplication.<TripApplication>list("tripId = ?1 and status <> 'REMOVED' order by createdAt",id).stream().map(this::view).toList();}
 @Transactional public View decide(User u,UUID id,String action){
  TripApplication found=TripApplication.findById(id);if(found==null)fail(404,"APPLICATION_NOT_FOUND");
  for(UUID uid:new java.util.TreeSet<>(java.util.List.of(u.id,found.applicantId))) {
   User current=User.findById(uid,LockModeType.PESSIMISTIC_WRITE);
   if(current==null)fail(404,"APPLICATION_NOT_FOUND");
   User.getEntityManager().refresh(current);
   if(!"ACTIVE".equals(current.status))fail(404,"APPLICATION_NOT_FOUND");
  }
  Trip t=locked(found.tripId);
  TripApplication.getEntityManager().refresh(found);active(u.id);
  if(action.equals("withdraw")){
   if(!found.applicantId.equals(u.id))fail(404,"APPLICATION_NOT_FOUND");
   if(!Set.of("PENDING","ACCEPTED").contains(found.status))fail(409,"APPLICATION_STATE");
   // Only a participant leaving the group matters to the organizer; a pending application just disappears.
   if("ACCEPTED".equals(found.status))notices.record(ApplicationNotices.Kind.WITHDREW,t,t.organizerId,found.id);
   found.retryAllowed="PENDING".equals(found.status);found.status="WITHDRAWN";
  }else{
   if(!t.organizerId.equals(u.id))fail(404,"APPLICATION_NOT_FOUND");
   open(t);active(found.applicantId);
   if(!"PENDING".equals(found.status))fail(409,"APPLICATION_STATE");
   if(action.equals("accept")){if(TripProposal.findById(t.id)!=null)fail(409,"PROPOSAL_PENDING");space(t);found.status="ACCEPTED";if(t.firstAcceptedAt==null)t.firstAcceptedAt=Instant.now();}
   else found.status="REJECTED";
   found.decidedAt=Instant.now();
   notices.record("ACCEPTED".equals(found.status)?ApplicationNotices.Kind.ACCEPTED:ApplicationNotices.Kind.REJECTED,t,found.applicantId,found.id);
  }
  found.updatedAt=Instant.now();return view(found);
 }
 @Transactional public List<ProfileDtos.PublicProfile> participants(UUID id){
  Trip t=Trip.findById(id);if(t==null)fail(404,"TRIP_NOT_FOUND");visible(t);
  List<UUID> ids=new ArrayList<>();ids.add(t.organizerId);
  for(TripApplication a:TripApplication.<TripApplication>list("tripId = ?1 and status = 'ACCEPTED'",id))ids.add(a.applicantId);
  List<ProfileDtos.PublicProfile> result=new ArrayList<>();
  for(UUID uid:ids){User u=User.findById(uid);TravelerProfile p=TravelerProfile.findById(uid);if(u!=null&&"ACTIVE".equals(u.status)&&p!=null)result.add(ProfileDtos.publicDto(p,u));}
  return result;
 }
 public record Member(ProfileDtos.PublicProfile profile, ProfileDtos.Contacts contacts){}
 public record Group(boolean consent,List<Member> members){}
 private TripApplication membership(UUID trip, UUID user){
  return TripApplication.find("tripId=?1 and applicantId=?2 and status='ACCEPTED'",trip,user).firstResult();
 }
 @Transactional public Group group(User user,UUID id,boolean consent){
  Trip trip=locked(id);visible(trip);active(user.id);
  boolean owner=trip.organizerId.equals(user.id);
  TripApplication viewer=membership(id,user.id);
  if(!owner && viewer==null)fail(403,"CONTACT_FORBIDDEN");
  if(consent){if(!owner)viewer.groupConsent=true;}
  boolean agreed=owner || viewer.groupConsent;
  List<Member> members=new ArrayList<>();
  for(var profile:participants(id)){
   boolean organizer=profile.userId().equals(trip.organizerId);
   boolean allowed=owner || organizer || (agreed && membership(id,profile.userId()).groupConsent);
   members.add(new Member(profile,allowed?ProfileDtos.contacts(ProfileContacts.findById(profile.userId())):null));
  }
  return new Group(agreed,members);
 }
 @Transactional public ProfileDtos.Contacts contacts(User u,UUID id,UUID target){
  Trip t=Trip.findById(id);if(t==null)fail(404,"TRIP_NOT_FOUND");visible(t);active(u.id);active(target);
  UUID applicant;
  if(u.id.equals(t.organizerId)&&!target.equals(u.id))applicant=target;
  else if(target.equals(t.organizerId)&&!target.equals(u.id))applicant=u.id;
  else {fail(403,"CONTACT_FORBIDDEN");return null;}
  if(TripApplication.count("tripId = ?1 and applicantId = ?2 and status = 'ACCEPTED'",id,applicant)!=1)fail(403,"CONTACT_FORBIDDEN");
  return ProfileDtos.contacts(ProfileContacts.findById(target));
 }
}
