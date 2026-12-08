package pl.travelbuddy.auth;

import io.quarkus.mailer.MockMailbox;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import jakarta.inject.Inject;
import org.junit.jupiter.api.*;
import pl.travelbuddy.TestDataClock;
import pl.travelbuddy.profiles.*;
import java.time.*;
import java.util.*;
import java.util.regex.Pattern;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
@TestProfile(EmailVerificationProfile.class)
class PhoneVerificationTest {
 static final String PASSWORD = "A long test passphrase 123!";
 @Inject RateLimiter limiter;
 @Inject MockMailbox mailbox;
 @Inject AuthCleanup cleanup;
 List<String> emails = new ArrayList<>();
 Response csrf;
 String phone;

 @BeforeEach void prepare() {
  TestDataClock.value = null; limiter.clear(); mailbox.clear();
  csrf = given().get("/api/v1/auth/csrf");
  phone = "+4860" + (1000000 + new Random().nextInt(8999999));
 }
 @AfterEach void cleanupUsers() { TestDataClock.value = null; QuarkusTransaction.requiringNew().run(() -> emails.forEach(e -> User.delete("email", e))); }

 RequestSpecification request(String session) {
  var r = given().contentType("application/json").header("Origin", "http://localhost:3000")
   .header("X-CSRF-TOKEN", csrf.jsonPath().getString("token")).cookies(csrf.cookies());
  if (session != null) r.cookie("session", session);
  return r;
 }
 String register() {
  String email = "phone-" + UUID.randomUUID() + "@example.test"; emails.add(email);
  return request(null).body(Map.of("email", email, "password", PASSWORD, "passwordConfirmation", PASSWORD,
   "locale", "en", "acceptTerms", true, "termsVersion", "local-draft-2")).post("/api/v1/auth/register")
   .then().statusCode(201).extract().cookie("session");
 }
 String sendCode(String session, String number) {
  request(session).body(Map.of("phone", number)).post("/api/v1/me/phone-verification").then().statusCode(202);
  var mail = mailbox.getMailsSentTo("sms+" + number.substring(number.length() - 2) + "@sms.local").getLast();
  assertTrue(mail.getText().startsWith("Your Travel Buddy code: "));
  assertFalse(mail.getText().contains(number));
  var m = Pattern.compile("([0-9]{6})").matcher(mail.getText()); assertTrue(m.find());
  return m.group(1);
 }
 Response confirm(String session, String code) { return request(session).body(Map.of("code", code)).post("/api/v1/me/phone-verification/confirm"); }
 String wrong(String code) { return code.equals("000000") ? "111111" : "000000"; }

 @Test void confirmsNumberWithoutStoringOrExposingIt() {
  String session = register();
  String code = sendCode(session, phone.substring(0, 3) + " " + phone.substring(3));
  confirm(session, wrong(code)).then().statusCode(400).body("code", is("CODE_INVALID"));
  confirm(session, code).then().statusCode(204);
  String me = given().cookie("session", session).get("/api/v1/me").then().statusCode(200)
   .body("phoneLast2", is(phone.substring(phone.length() - 2))).extract().asString();
  assertFalse(me.contains(phone.substring(3)));
  QuarkusTransaction.requiringNew().run(() -> {
   User u = User.find("email", emails.get(0)).firstResult();
   assertEquals(List.of("PHONE"), ProfileDtos.publicDto(new TravelerProfile() {{ userId = u.id; displayName = "x"; age = 30; languages = new String[]{"pl"}; travelStyles = new String[]{"trekking"}; }}, u).verifications());
   var row = (Object[]) User.getEntityManager().createNativeQuery("SELECT verified_hmac, pending_hmac, code_hash FROM {h-schema}phone_verifications WHERE user_id = :id").setParameter("id", u.id).getSingleResult();
   assertNotNull(row[0]); assertNull(row[1]); assertNull(row[2]);
  });
  confirm(session, code).then().statusCode(400).body("code", is("CODE_EXPIRED"));
  request(session).delete("/api/v1/me/phone-verification").then().statusCode(204);
  given().cookie("session", session).get("/api/v1/me").then().body("phoneLast2", nullValue());
 }

 @Test void attemptsExpiryAndValidationAreEnforced() {
  String session = register();
  String code = sendCode(session, phone);
  for (int i = 0; i < 4; i++) confirm(session, wrong(code)).then().statusCode(400);
  confirm(session, wrong(code)).then().statusCode(429).body("code", is("CODE_ATTEMPTS"));
  confirm(session, code).then().statusCode(429);
  String second = sendCode(session, phone);
  TestDataClock.value = Instant.now().plus(Duration.ofMinutes(11));
  confirm(session, second).then().statusCode(400).body("code", is("CODE_EXPIRED"));
  cleanup.clean();
  QuarkusTransaction.requiringNew().run(() -> assertEquals(0, PhoneVerification.count()));
  TestDataClock.value = null;
  for (String bad : List.of("123", "0048601234567", "+48 abc 123 456", "+0123456789"))
   request(session).body(Map.of("phone", bad)).post("/api/v1/me/phone-verification").then().statusCode(400).body("code", is("INVALID_PHONE"));
  confirm(session, "12ab56").then().statusCode(400);
 }

 @Test void numberBelongsToOneAccountAndSendingIsLimited() {
  String first = register(), second = register();
  confirm(first, sendCode(first, phone)).then().statusCode(204);
  request(second).body(Map.of("phone", phone)).post("/api/v1/me/phone-verification").then().statusCode(409).body("code", is("PHONE_UNAVAILABLE"));
  String other = "+4861" + phone.substring(5);
  // The rejected attempt above also counts towards the hourly limit (3), which hinders probing numbers.
  sendCode(second, other); sendCode(second, other);
  request(second).body(Map.of("phone", other)).post("/api/v1/me/phone-verification").then().statusCode(429);
  request(null).body(Map.of("phone", phone)).post("/api/v1/me/phone-verification").then().statusCode(401);
  given().contentType("application/json").cookie("session", second).body(Map.of("phone", phone)).post("/api/v1/me/phone-verification").then().statusCode(403);
 }

 @Test void accountDeletionReleasesNumber() {
  String first = register();
  confirm(first, sendCode(first, phone)).then().statusCode(204);
  QuarkusTransaction.requiringNew().run(() -> User.delete("email", emails.get(0)));
  String second = register();
  confirm(second, sendCode(second, phone)).then().statusCode(204);
 }
}
