package pl.travelbuddy.profiles;
import pl.travelbuddy.auth.*;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.validation.Validator;
import jakarta.validation.constraints.Email;
import java.time.*;
import java.util.*;
@ApplicationScoped
public class ProfileService {
 @Inject pl.travelbuddy.auth.EmailVerification verification;
 public static final Set<String> LANGUAGES=Set.of("pl","en","de","fr","es","it","pt","uk","cs","sk","nl","sv","no","da","fi","el","tr","ar","zh","ja","ko","hi");
 /** Selectable travel styles (8B, PLAN-8 §7.2). */
 public static final Set<String> STYLES=Set.of("backpacking","trekking","nature_wildlife","road_trip","city_break","culture_local","relax_beach","sports_extreme");
 /** Archived codes stay valid on records that already have them but cannot be newly chosen (D5). */
 public static final Set<String> LEGACY_STYLES=Set.of("comfort");
 public static Set<String> styles(String[] current){
  if(current==null)return STYLES;
  var allowed=new HashSet<>(STYLES);
  for(String code:current)if(LEGACY_STYLES.contains(code))allowed.add(code);
  return allowed;
 }
 @Inject pl.travelbuddy.PhotoStore photos;
 @Inject Validator validator;
 public record EmailValue(@Email String value) {}
 static void invalid(String field) { throw new AuthProblem(400,"INVALID_"+field); }
 static void fields(JsonNode n,Set<String> allowed) {
  if(n==null || !n.isObject()) invalid("INPUT");
  n.fieldNames().forEachRemaining(k->{ if(!allowed.contains(k)) invalid("INPUT"); });
 }
 static String text(JsonNode n,String key,boolean required,int max,String code) {
  if(n==null || n.isNull()) { if(required) invalid(code); return null; }
  if(!n.isTextual()) invalid(code);
  String s=n.textValue().strip();
  if(s.isEmpty()) { if(required) invalid(code); return null; }
  if(s.length()>max || s.indexOf('<')>=0 || s.indexOf('>')>=0) invalid(code);
  return s;
 }
 public ProfileDtos.Me me(User user) {
  TravelerProfile p=TravelerProfile.findById(user.id); ProfileContacts c=ProfileContacts.findById(user.id);
  boolean complete=p!=null, contact=c!=null && (c.contactEmail!=null || c.instagramHandle!=null || c.whatsappE164!=null);
  return new ProfileDtos.Me(user.id,user.email,ProfileDtos.own(p),ProfileDtos.contacts(c),complete,contact,complete&&contact,user.emailVerifiedAt!=null,verification.required(),PhoneVerifications.verifiedLast2(user.id));
 }
 void lock(User user) {
  User current=User.findById(user.id,LockModeType.PESSIMISTIC_WRITE);
  if(current!=null) User.getEntityManager().refresh(current);
  if(current==null || !"ACTIVE".equals(current.status)) throw new AuthProblem(401,"UNAUTHENTICATED");
 }
 @Transactional public ProfileDtos.Me update(User user,JsonNode input) {
  fields(input,Set.of("profile","contacts"));
  replaceContacts(user,input.get("contacts"));
  return patch(user,input.get("profile"));
 }
 @Transactional public ProfileDtos.Me patch(User user,JsonNode n) {
  lock(user); fields(n,Set.of("displayName","age","bio","languages","travelStyles","version","photos","preferences","publicPreferences"));
  TravelerProfile p=TravelerProfile.findById(user.id); boolean fresh=p==null;
  if(!n.has("version") || !n.get("version").isIntegralNumber() || !n.get("version").canConvertToInt()) invalid("VERSION");
  if(n.get("version").intValue()!=(fresh?0:p.version)) throw new AuthProblem(409,"PROFILE_VERSION_CONFLICT");
  if(fresh) { p=new TravelerProfile();p.userId=user.id;p.version=1;p.createdAt=Instant.now(); }
  if(fresh || n.has("displayName")) { p.displayName=text(n.get("displayName"),"displayName",true,60,"DISPLAY_NAME");if(p.displayName.length()<2) invalid("DISPLAY_NAME"); }
  if(fresh || n.has("age")) {
   JsonNode age=n.get("age");if(age==null || !age.isIntegralNumber() || !age.canConvertToInt() || age.intValue()<18 || age.intValue()>120) invalid("AGE");
   if(fresh || p.age!=age.intValue()) p.ageUpdatedAt=LocalDate.now(ZoneOffset.UTC);
   p.age=(short)age.intValue();
  }
  if(n.has("bio")) p.bio=text(n.get("bio"),"bio",false,1000,"BIO");
  if(fresh || n.has("languages")) p.languages=pl.travelbuddy.shared.Vocabulary.codes(n.get("languages"),LANGUAGES,1,10,"LANGUAGES");
  if(fresh || n.has("travelStyles")) p.travelStyles=pl.travelbuddy.shared.Vocabulary.codes(n.get("travelStyles"),styles(fresh?null:p.travelStyles),1,4,"TRAVEL_STYLES");
  if(n.has("preferences")) p.preferences=Preferences.normalize(n.get("preferences"));
  if(n.has("publicPreferences")) p.publicPreferences=Preferences.publicFields(n.get("publicPreferences"));
  if(n.has("photos")){
   UUID[] selection=photos.replace(n.get("photos"),p.photo==null?new UUID[0]:new UUID[]{p.photo},1);
   p.photo=selection.length==0?null:selection[0];
  }
  p.updatedAt=Instant.now();
  if(fresh) p.persist();
  try { TravelerProfile.getEntityManager().flush(); } catch(jakarta.persistence.OptimisticLockException e) { throw new AuthProblem(409,"PROFILE_VERSION_CONFLICT"); }
  return me(user);
 }
 @Transactional public ProfileDtos.Me contacts(User user,JsonNode n) {
  replaceContacts(user,n);
  // A legacy contacts-only write also invalidates an open combined editor.
  TravelerProfile profile=TravelerProfile.findById(user.id);
  if(profile!=null)profile.updatedAt=Instant.now();
  TravelerProfile.getEntityManager().flush();
  return me(user);
 }
 private void replaceContacts(User user,JsonNode n){
  lock(user); fields(n,Set.of("contactEmail","instagramHandle","whatsappE164"));
  String email=text(n.get("contactEmail"),"contactEmail",false,254,"CONTACT_EMAIL");
  if(email!=null && !validator.validate(new EmailValue(email)).isEmpty()) invalid("CONTACT_EMAIL");
  String instagram=text(n.get("instagramHandle"),"instagramHandle",false,31,"INSTAGRAM");
  if(instagram!=null && instagram.startsWith("@")) instagram=instagram.substring(1);
  if(instagram!=null && !instagram.matches("[A-Za-z0-9._]{1,30}")) invalid("INSTAGRAM");
  String whatsapp=text(n.get("whatsappE164"),"whatsappE164",false,16,"WHATSAPP");
  if(whatsapp!=null && !whatsapp.matches("[+][1-9][0-9]{1,14}")) invalid("WHATSAPP");
  ProfileContacts c=ProfileContacts.findById(user.id);
  boolean fresh=c==null;
  if(fresh) { c=new ProfileContacts();c.userId=user.id; }
  c.contactEmail=email;c.instagramHandle=instagram;c.whatsappE164=whatsapp;c.updatedAt=Instant.now();
  if(fresh) c.persist();
 }
 public ProfileDtos.PublicProfile publicProfile(UUID id) {
  User u=User.findById(id);TravelerProfile p=TravelerProfile.findById(id);
  if(u==null || !"ACTIVE".equals(u.status) || p==null) throw new AuthProblem(404,"PROFILE_NOT_FOUND");
  return ProfileDtos.publicDto(p,u);
 }
}
