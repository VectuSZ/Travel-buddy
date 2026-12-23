package pl.travelbuddy.auth;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import jakarta.inject.Inject;
import org.junit.jupiter.api.*;
import pl.travelbuddy.profiles.TravelerProfile;
import java.util.*;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class ProfilePreferencesTest {
 static final String PASSWORD = "A long test passphrase 123!";
 @Inject RateLimiter limiter;
 String email, session, userId;
 Response csrf;

 @BeforeEach void prepare() {
  limiter.clear();
  email = "prefs-" + UUID.randomUUID() + "@example.test";
  csrf = given().get("/api/v1/auth/csrf");
  session = request().body(Map.of("email", email, "password", PASSWORD, "passwordConfirmation", PASSWORD,
   "locale", "pl", "acceptTerms", true, "termsVersion", "local-draft-2")).post("/api/v1/auth/register").then().statusCode(201).extract().cookie("session");
  userId = given().cookie("session", session).get("/api/v1/me").path("userId");
 }
 @AfterEach void cleanup() { QuarkusTransaction.requiringNew().run(() -> User.delete("email", email)); }
 RequestSpecification request() {
  var r = given().contentType("application/json").header("Origin", "http://localhost:3000")
   .header("X-CSRF-TOKEN", csrf.jsonPath().getString("token")).cookies(csrf.cookies());
  return session == null ? r : r.cookie("session", session);
 }
 Map<String, Object> profile(int version, Map<String, Object> extra) {
  var p = new HashMap<String, Object>(Map.of("displayName", "Prefs", "age", 30, "languages", List.of("pl"), "travelStyles", List.of("road_trip"), "version", version));
  p.putAll(extra);
  return Map.of("contacts", Map.of("contactEmail", "contact@example.test"), "profile", p);
 }
 Response patch(int version, Map<String, Object> extra) { return request().body(profile(version, extra)).patch("/api/v1/me"); }

 @Test void preferencesAreOptionalAndOnlyPublicFieldsArePublished() {
  patch(0, Map.of()).then().statusCode(200).body("profile.preferences", anEmptyMap()).body("profile.publicPreferences", empty());
  var prefs = new LinkedHashMap<String, Object>();
  prefs.put("pace", "calm"); prefs.put("togetherScale", 3); prefs.put("motivations", List.of("nature", "rest", "nature"));
  prefs.put("spendingLevel", "saving"); prefs.put("groupSize", null); prefs.put("meetBefore", List.of());
  patch(1, Map.of("preferences", prefs, "publicPreferences", List.of("pace", "motivations")))
   .then().statusCode(200)
   .body("profile.preferences.keySet()", containsInAnyOrder("pace", "togetherScale", "motivations", "spendingLevel"))
   .body("profile.preferences.motivations", contains("nature", "rest"))
   .body("profile.publicPreferences", contains("pace", "motivations"));
  String pub = given().get("/api/v1/profiles/" + userId).then().statusCode(200)
   .body("preferences.keySet()", containsInAnyOrder("pace", "motivations")).extract().asString();
  assertFalse(pub.contains("saving"));
  assertFalse(pub.contains("togetherScale"));
 }

 /** B0: the editor publishes filled fields, but values stored earlier as comparison-only stay private until confirmed. */
 @Test void clearedFieldDisappearsAndEarlierPrivateValueStaysHidden() {
  patch(0, Map.of("preferences", Map.of("pace", "calm", "spendingLevel", "saving"), "publicPreferences", List.of())).then().statusCode(200);
  given().get("/api/v1/profiles/" + userId).then().statusCode(200).body("preferences", anEmptyMap());
  patch(1, Map.of("preferences", Map.of("pace", "calm", "spendingLevel", "saving", "groupSize", "two"), "publicPreferences", List.of("groupSize"))).then().statusCode(200);
  String pub = given().get("/api/v1/profiles/" + userId).then().body("preferences.keySet()", contains("groupSize")).extract().asString();
  assertFalse(pub.contains("calm") || pub.contains("saving"));
  patch(2, Map.of("preferences", Map.of("pace", "calm", "spendingLevel", "saving"), "publicPreferences", List.of("pace"))).then().statusCode(200);
  given().get("/api/v1/profiles/" + userId).then().body("preferences.keySet()", contains("pace"));
 }

 @Test void invalidCodesAreRejected() {
  patch(0, Map.of()).then().statusCode(200);
  patch(1, Map.of("preferences", Map.of("pace", "fast"))).then().statusCode(400).body("code", is("INVALID_PREFERENCE_PACE"));
  patch(1, Map.of("preferences", Map.of("smoking", "no"))).then().statusCode(400).body("code", is("INVALID_PREFERENCES"));
  patch(1, Map.of("preferences", Map.of("togetherScale", 6))).then().statusCode(400).body("code", is("INVALID_PREFERENCE_TOGETHER_SCALE"));
  patch(1, Map.of("preferences", Map.of("motivations", List.of("a", "b")))).then().statusCode(400);
  patch(1, Map.of("preferences", Map.of("motivations", List.of("discovery", "adventure", "nature", "rest", "low_cost", "independence")))).then().statusCode(400);
  patch(1, Map.of("publicPreferences", List.of("email"))).then().statusCode(400).body("code", is("INVALID_PUBLIC_PREFERENCES"));
  patch(1, Map.of("preferences", List.of())).then().statusCode(400);
 }

 @Test void archivedComfortStyleIsKeptButNotSelectable() {
  request().body(Map.of("contacts", Map.of("contactEmail", "contact@example.test"), "profile", Map.of("displayName", "Prefs", "age", 30, "languages", List.of("pl"), "travelStyles", List.of("comfort"), "version", 0)))
   .patch("/api/v1/me").then().statusCode(400).body("code", is("INVALID_TRAVEL_STYLES"));
  patch(0, Map.of()).then().statusCode(200);
  QuarkusTransaction.requiringNew().run(() -> ((TravelerProfile) TravelerProfile.findById(UUID.fromString(userId))).travelStyles = new String[]{"comfort"});
  // @Version: the direct entity update above bumps the version from 1 to 2.
  patch(2, Map.of("travelStyles", List.of("comfort", "trekking"))).then().statusCode(200).body("profile.travelStyles", contains("comfort", "trekking"));
  patch(3, Map.of("travelStyles", List.of("trekking"))).then().statusCode(200);
  patch(4, Map.of("travelStyles", List.of("comfort"))).then().statusCode(400);
 }
}
