package pl.travelbuddy;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import jakarta.inject.Inject;
import org.junit.jupiter.api.*;
import pl.travelbuddy.auth.*;
import pl.travelbuddy.profiles.ProfileService;
import java.time.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
@QuarkusTest
@TestProfile(EmailVerificationProfile.class)
class EmailVerificationGuardTest extends ApplicationFixture {
 @Inject ProfileService profiles;
 void verify(User u){QuarkusTransaction.requiringNew().run(()->((User)User.findById(u.id)).emailVerifiedAt=Instant.now());}
 String code(Runnable action){return assertThrows(AuthProblem.class,action::run).code;}
 @Test void applyingRequiresVerifiedEmailAndExistingApplicationsStay(){
  assertEquals("EMAIL_NOT_VERIFIED",code(()->apply(b)));
  verify(b);
  assertEquals("PENDING",apply(b).status());
  // Existing records keep their state even if the guard applies to new actions only.
  QuarkusTransaction.requiringNew().run(()->assertEquals(1,TripApplication.count("tripId=?1 and applicantId=?2",trip,b.id)));
 }
 @Test void publishingRequiresVerifiedEmail(){
  var body=json.createObjectNode().put("title","Draft").put("itinerary","Plan").put("lookingFor","People").put("contentLanguage","pl")
   .put("dateMode","EXACT").put("dateFrom","2027-03-01").put("dateTo","2027-03-05").put("targetPeople",3).put("budgetMin",100).put("budgetMax",200);
  body.putArray("styles").add("trekking");body.putArray("locations").addObject().put("countryCode","PL");
  User organizer=QuarkusTransaction.requiringNew().call(()->User.findById(a.id));
  var draft=QuarkusTransaction.requiringNew().call(()->trips.create(organizer,body));
  try{
   var version=json.createObjectNode().put("version",draft.version());
   assertEquals("EMAIL_NOT_VERIFIED",code(()->QuarkusTransaction.requiringNew().call(()->trips.transition(User.findById(a.id),draft.id(),version,true))));
   verify(a);
   assertEquals("OPEN",QuarkusTransaction.requiringNew().call(()->trips.transition(User.findById(a.id),draft.id(),version,true)).status());
  }finally{QuarkusTransaction.requiringNew().run(()->{TripLocation.delete("tripId",draft.id());Trip.deleteById(draft.id());});}
 }
 @Test void publicProfileShowsJoinMonthAndBadgeWithoutAddress(){
  var before=QuarkusTransaction.requiringNew().call(()->profiles.publicProfile(c.id));
  assertEquals(List.of(),before.verifications());
  assertTrue(before.memberSince().matches("\\d{4}-\\d{2}"));
  verify(c);
  assertEquals(List.of("EMAIL"),QuarkusTransaction.requiringNew().call(()->profiles.publicProfile(c.id)).verifications());
  assertFalse(before.toString().contains(c.email));
 }
}
