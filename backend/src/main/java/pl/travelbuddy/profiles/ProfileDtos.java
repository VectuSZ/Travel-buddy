package pl.travelbuddy.profiles;
import java.util.UUID;
import java.time.LocalDate;
public final class ProfileDtos {
 public record PublicProfile(UUID userId,String displayName,int age,String bio,String[] languages,String[] travelStyles,UUID photo,String memberSince,java.util.List<String> verifications,java.util.Map<String,Object> preferences,boolean moderator) {}
 public record OwnProfile(String displayName,int age,LocalDate ageUpdatedAt,String bio,String[] languages,String[] travelStyles,int version,UUID photo,java.util.Map<String,Object> preferences,String[] publicPreferences) {}
 public record Contacts(String contactEmail,String instagramHandle,String whatsappE164) {}
 public record Me(UUID userId,String email,OwnProfile profile,Contacts contacts,boolean profileComplete,boolean hasContact,boolean readyToParticipate,boolean emailVerified,boolean emailVerificationRequired,String phoneLast2) {}
 static java.util.List<String> verifications(pl.travelbuddy.auth.User u) {
  var result=new java.util.ArrayList<String>();
  if(u.emailVerifiedAt!=null)result.add("EMAIL");
  if(pl.travelbuddy.auth.PhoneVerifications.verifiedLast2(u.id)!=null)result.add("PHONE");
  return java.util.List.copyOf(result);
 }
 /** Public trust labels (D2): month of joining and separate verification badges, never the address itself. */
 public static PublicProfile publicDto(TravelerProfile p,pl.travelbuddy.auth.User u) {
  String since=u.createdAt.atZone(java.time.ZoneId.of("Europe/Warsaw")).format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM"));
  return new PublicProfile(p.userId,p.displayName,p.age,p.bio,p.languages,p.travelStyles,p.photo,since,verifications(u),Preferences.visible(p.preferences,p.publicPreferences),"ADMIN".equals(u.role));
 }
 public static OwnProfile own(TravelerProfile p) { return p==null?null:new OwnProfile(p.displayName,p.age,p.ageUpdatedAt,p.bio,p.languages,p.travelStyles,p.version,p.photo,Preferences.read(p.preferences),p.publicPreferences); }
 public static Contacts contacts(ProfileContacts c) { return c==null?new Contacts(null,null,null):new Contacts(c.contactEmail,c.instagramHandle,c.whatsappE164); }
}
