package pl.travelbuddy.auth;

import io.quarkus.mailer.*;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import jakarta.inject.Inject;
import org.junit.jupiter.api.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

/** Stage B2: changing the password while signed in. */
@QuarkusTest
class PasswordChangeTest {
 static final String OLD = "A long test passphrase 123!", NEW = "A different long passphrase 456!";
 @Inject RateLimiter limiter;
 @Inject MockMailbox mailbox;
 String email;
 Response csrf;

 @BeforeEach void prepare() {
  limiter.clear(); mailbox.clear();
  email = "password-" + UUID.randomUUID() + "@example.test";
  csrf = given().get("/api/v1/auth/csrf");
 }
 @AfterEach void cleanup() { limiter.clear(); QuarkusTransaction.requiringNew().run(() -> User.delete("email", email)); }

 RequestSpecification request(String session) {
  var r = given().contentType("application/json").header("Origin", "http://localhost:3000").header("X-CSRF-TOKEN", csrf.<String>path("token")).cookies(csrf.cookies());
  return session == null ? r : r.cookie("session", session);
 }
 String register(String locale) {
  return request(null).body(Map.of("email", email, "password", OLD, "passwordConfirmation", OLD, "locale", locale, "acceptTerms", true, "termsVersion", "local-draft-2"))
   .post("/api/v1/auth/register").then().statusCode(201).extract().cookie("session");
 }
 Response login(String password) { return request(null).body(Map.of("email", email, "password", password)).post("/api/v1/auth/login"); }
 Response change(String session, String current, String next) {
  return request(session).body(Map.of("currentPassword", current, "newPassword", next)).post("/api/v1/me/password");
 }
 void session(String token, int status) { given().cookie("session", token).get("/api/v1/auth/session").then().statusCode(status); }
 List<Mail> notices(int expected) throws InterruptedException {
  long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
  while (mailbox.getMailsSentTo(email).size() < expected && System.nanoTime() < deadline) Thread.sleep(20);
  assertEquals(expected, mailbox.getMailsSentTo(email).size());
  return mailbox.getMailsSentTo(email);
 }

 @Test void changeKeepsOnlyThisSessionAndInforms() throws Exception {
  String here = register("pl"), other = login(OLD).then().statusCode(204).extract().cookie("session");
  request(null).body(Map.of("email", email)).post("/api/v1/auth/password-reset/request").then().statusCode(202);
  String reset = notices(1).getFirst().getText().replaceAll("(?s).*#token=", "").strip();
  mailbox.clear();
  change(here, OLD, NEW).then().statusCode(204).header("Cache-Control", "private, no-store").body(is(emptyString()));
  session(here, 200); session(other, 401);
  login(OLD).then().statusCode(401);
  login(NEW).then().statusCode(204);
  request(null).body(Map.of("token", reset, "password", OLD, "passwordConfirmation", OLD)).post("/api/v1/auth/password-reset/confirm").then().statusCode(400);
  Mail mail = notices(1).getFirst();
  assertEquals("Travel Buddy: hasło zostało zmienione", mail.getSubject());
  for (String secret : List.of("http", OLD, NEW, email)) assertFalse(mail.getText().contains(secret));
 }

 @Test void englishAccountGetsEnglishNotice() throws Exception {
  change(register("en"), OLD, NEW).then().statusCode(204);
  assertEquals("Travel Buddy: your password was changed", notices(1).getFirst().getSubject());
 }

 @Test void refusalsChangeNothing() throws Exception {
  String here = register("pl"), other = login(OLD).cookie("session");
  change(here, "Not the current password", NEW).then().statusCode(401).body("code", is("INVALID_CREDENTIALS"));
  change(here, OLD, "too short").then().statusCode(400).body("code", is("VALIDATION_FAILED"));
  change(here, OLD, "x".repeat(1025)).then().statusCode(400);
  request(here).body("{}").post("/api/v1/me/password").then().statusCode(400);
  change(null, OLD, NEW).then().statusCode(401);
  given().contentType("application/json").cookie("session", here).body(Map.of("currentPassword", OLD, "newPassword", NEW)).post("/api/v1/me/password").then().statusCode(403);
  session(here, 200); session(other, 200);
  login(OLD).then().statusCode(204);
  Thread.sleep(200); notices(0);
 }

 @Test void attemptsShareTheReauthenticationLimit() {
  String here = register("pl");
  for (int i = 0; i < 5; i++) {
   change(here, "Not the current password", NEW).then().statusCode(401);
   request(here).body(Map.of("password", "Not the current password")).post("/api/v1/auth/reauthenticate").then().statusCode(401);
  }
  change(here, OLD, NEW).then().statusCode(429).body("code", is("RATE_LIMITED"));
  login(OLD).then().statusCode(204);
 }

 @Test void googleOnlyAccountHasNoPasswordToChange() {
  String here = register("pl");
  QuarkusTransaction.requiringNew().run(() -> User.update("passwordHash = null where email = ?1", email));
  change(here, OLD, NEW).then().statusCode(409).body("code", is("PASSWORD_NOT_SET"));
  session(here, 200);
 }
}
