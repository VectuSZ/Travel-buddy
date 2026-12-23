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
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.Pattern;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
@TestProfile(EmailVerificationProfile.class)
class EmailVerificationTest {
 static final String PASSWORD = "A long test passphrase 123!";
 @Inject RateLimiter limiter;
 @Inject MockMailbox mailbox;
 String email;
 Response csrf;

 @BeforeEach void prepare() {
  TestDataClock.value = null; limiter.clear(); mailbox.clear();
  email = "verify-" + UUID.randomUUID() + "@example.test";
  csrf = given().get("/api/v1/auth/csrf");
 }
 @AfterEach void cleanup() { TestDataClock.value = null; QuarkusTransaction.requiringNew().run(() -> User.delete("email", email)); }

 RequestSpecification request(String session) {
  var r = given().contentType("application/json").header("Origin", "http://localhost:3000")
   .header("X-CSRF-TOKEN", csrf.jsonPath().getString("token")).cookies(csrf.cookies());
  if (session != null) r.cookie("session", session);
  return r;
 }
 String register() {
  return request(null).body(Map.of("email", email, "password", PASSWORD, "passwordConfirmation", PASSWORD,
   "locale", "pl", "acceptTerms", true, "termsVersion", "local-draft-2")).post("/api/v1/auth/register")
   .then().statusCode(201).extract().cookie("session");
 }
 String requestToken(String session) {
  request(session).post("/api/v1/me/email-verification").then().statusCode(202);
  var mail = mailbox.getMailsSentTo(email).getLast();
  assertEquals("Travel Buddy: potwierdź adres e-mail", mail.getSubject());
  var m = Pattern.compile("/verify-email#token=([A-Za-z0-9_-]{43})").matcher(mail.getText());
  assertTrue(m.find());
  return m.group(1);
 }
 Response confirm(String token) { return request(null).body(Map.of("token", token)).post("/api/v1/auth/email-verification/confirm"); }
 void me(String session, boolean verified) {
  given().cookie("session", session).get("/api/v1/me").then().statusCode(200)
   .body("emailVerified", is(verified)).body("emailVerificationRequired", is(true));
 }

 @Test void localAccountConfirmsOnceAndCannotRequestAgain() {
  String session = register();
  me(session, false);
  given().contentType("application/json").cookie("session", session).post("/api/v1/me/email-verification").then().statusCode(403);
  String token = requestToken(session);
  confirm(token).then().statusCode(204).header("Cache-Control", "no-store");
  me(session, true);
  confirm(token).then().statusCode(400).body("code", is("TOKEN_INVALID"));
  request(session).post("/api/v1/me/email-verification").then().statusCode(409).body("code", is("EMAIL_ALREADY_VERIFIED"));
  confirm("not-a-token").then().statusCode(400);
  request(null).post("/api/v1/me/email-verification").then().statusCode(401);
 }

 @Test void resendInvalidatesPreviousLinkAndIsLimited() {
  String session = register();
  String first = requestToken(session), second = requestToken(session);
  requestToken(session);
  request(session).post("/api/v1/me/email-verification").then().statusCode(429);
  confirm(first).then().statusCode(400);
  confirm(second).then().statusCode(400);
  me(session, false);
 }

 @Test void limitCounterFollowsSendingAndVerification() {
  String session = register();
  request(null).get("/api/v1/me/email-verification").then().statusCode(401);
  status(session).body("verified", is(false)).body("required", is(true)).body("limit", is(3)).body("remaining", is(3)).body("retryAfterSeconds", is(0));
  request(session).post("/api/v1/me/email-verification").then().statusCode(202).body("remaining", is(2)).body("retryAfterSeconds", is(0));
  requestToken(session);
  String last = requestToken(session);
  // One hour from the first link; reading the counter does not use up an attempt.
  for (int i = 0; i < 2; i++) status(session).body("remaining", is(0)).body("retryAfterSeconds", allOf(greaterThan(3500), lessThanOrEqualTo(3600)));
  request(session).post("/api/v1/me/email-verification").then().statusCode(429).body("code", is("RATE_LIMITED"));
  confirm(last).then().statusCode(204);
  status(session).body("verified", is(true));
 }
 io.restassured.response.ValidatableResponse status(String session) {
  return given().cookie("session", session).get("/api/v1/me/email-verification").then().statusCode(200).header("Cache-Control", "private, no-store");
 }

 @Test void subjectDoesNotDeclineTheConfigurableName() {
  assertEquals("Wspólna Droga: potwierdź adres e-mail", EmailVerification.subject("Wspólna Droga", false));
  assertEquals("Confirm your Wspólna Droga email address", EmailVerification.subject("Wspólna Droga", true));
 }

 @Test void expiredAndWrongPurposeTokensAreRejected() {
  String session = register();
  String token = requestToken(session);
  TestDataClock.value = Instant.now().plus(Duration.ofHours(24)).plusSeconds(5);
  confirm(token).then().statusCode(400);
  TestDataClock.value = null;
  limiter.clear();
  String fresh = requestToken(session);
  request(null).body(Map.of("token", fresh, "password", "Another long passphrase 789!", "passwordConfirmation", "Another long passphrase 789!"))
   .post("/api/v1/auth/password-reset/confirm").then().statusCode(400);
  request(null).body(Map.of("email", email)).post("/api/v1/auth/password-reset/request").then().statusCode(202);
  var m = Pattern.compile("#token=([A-Za-z0-9_-]{43})").matcher(mailbox.getMailsSentTo(email).getLast().getText());
  assertTrue(m.find());
  confirm(m.group(1)).then().statusCode(400);
  // A completed password reset must not consume the pending verification link.
  request(null).body(Map.of("token", m.group(1), "password", "Another long passphrase 789!", "passwordConfirmation", "Another long passphrase 789!"))
   .post("/api/v1/auth/password-reset/confirm").then().statusCode(204);
  confirm(fresh).then().statusCode(204);
 }

 @Test void concurrentConfirmationsSucceedOnce() throws Exception {
  String token = requestToken(register());
  var pool = Executors.newFixedThreadPool(2);
  try {
   var start = new CountDownLatch(1);
   Callable<Integer> call = () -> { start.await(); return confirm(token).statusCode(); };
   var a = pool.submit(call); var b = pool.submit(call);
   start.countDown();
   List<Integer> codes = new ArrayList<>(List.of(a.get(30, TimeUnit.SECONDS), b.get(30, TimeUnit.SECONDS)));
   Collections.sort(codes);
   assertEquals(List.of(204, 400), codes);
  } finally { pool.shutdownNow(); }
 }

 @Test void alreadyVerifiedGoogleStyleAccountNeedsNoLink() {
  String session = register();
  QuarkusTransaction.requiringNew().run(() -> ((User) User.find("email", email).firstResult()).emailVerifiedAt = Instant.now());
  me(session, true);
  request(session).post("/api/v1/me/email-verification").then().statusCode(409);
  assertTrue(mailbox.getMailsSentTo(email) == null || mailbox.getMailsSentTo(email).isEmpty());
 }
}
