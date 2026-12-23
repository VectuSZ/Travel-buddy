package pl.travelbuddy.auth;

import io.quarkus.mailer.MockMailbox;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import jakarta.inject.Inject;
import org.junit.jupiter.api.*;
import java.time.Instant;
import java.util.*;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

/** Default configuration: the phone feature is hidden, also for accounts confirmed before it was turned off. */
@QuarkusTest
class PhoneVerificationDisabledTest {
 static final String PASSWORD = "A long test passphrase 123!";
 @Inject RateLimiter limiter;
 @Inject MockMailbox mailbox;
 String email;
 Response csrf;

 @BeforeEach void prepare() {
  limiter.clear(); mailbox.clear();
  email = "phone-off-" + UUID.randomUUID() + "@example.test";
  csrf = given().get("/api/v1/auth/csrf");
 }
 @AfterEach void cleanup() { QuarkusTransaction.requiringNew().run(() -> User.delete("email", email)); }

 RequestSpecification request(String session) {
  var r = given().contentType("application/json").header("Origin", "http://localhost:3000")
   .header("X-CSRF-TOKEN", csrf.jsonPath().getString("token")).cookies(csrf.cookies());
  if (session != null) r.cookie("session", session);
  return r;
 }

 @Test void endpointsAreMissingAndEarlierConfirmationIsNotShown() {
  String session = request(null).body(Map.of("email", email, "password", PASSWORD, "passwordConfirmation", PASSWORD,
   "locale", "pl", "acceptTerms", true, "termsVersion", "local-draft-2")).post("/api/v1/auth/register")
   .then().statusCode(201).extract().cookie("session");
  request(session).body(Map.of("displayName", "Hidden phone", "age", 30, "languages", List.of("pl"), "travelStyles", List.of("trekking"), "version", 0))
   .patch("/api/v1/me/profile").then().statusCode(200);
  UUID id = UUID.fromString(given().cookie("session", session).get("/api/v1/me").path("userId"));
  QuarkusTransaction.requiringNew().run(() -> {
   var v = new PhoneVerification(); v.userId = id; v.verifiedHmac = Tokens.hash(email); v.verifiedLast2 = "42";
   v.verifiedAt = Instant.now(); v.updatedAt = v.verifiedAt; v.persist();
  });

  request(session).body(Map.of("phone", "+48600123142")).post("/api/v1/me/phone-verification").then().statusCode(404).body("code", is("NOT_FOUND"));
  request(session).body(Map.of("code", "123456")).post("/api/v1/me/phone-verification/confirm").then().statusCode(404).body("code", is("NOT_FOUND"));
  request(session).delete("/api/v1/me/phone-verification").then().statusCode(404).body("code", is("NOT_FOUND"));
  // The same answer without a session, so the endpoint does not reveal that it exists.
  request(null).body(Map.of("phone", "+48600123142")).post("/api/v1/me/phone-verification").then().statusCode(404);
  assertEquals(0, mailbox.getTotalMessagesSent());

  given().cookie("session", session).get("/api/v1/me").then().statusCode(200).body("phoneLast2", nullValue());
  given().get("/api/v1/profiles/" + id).then().statusCode(200).body("verifications", empty());
  // Hiding the feature keeps the stored data; turning the flag on restores the label.
  QuarkusTransaction.requiringNew().run(() -> assertEquals(1, PhoneVerification.count("userId", id)));
 }
}
