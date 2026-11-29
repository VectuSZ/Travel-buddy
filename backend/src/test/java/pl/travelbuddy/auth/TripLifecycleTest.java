package pl.travelbuddy.auth;
import pl.travelbuddy.*;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import jakarta.inject.Inject;
import org.junit.jupiter.api.*;
import java.util.*;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
@QuarkusTest
class TripLifecycleTest {
 @Inject PhotoStore photos;
 @Inject RateLimiter limiter;
 Response csrf;String session,owner;List<String> emails=new ArrayList<>();
 RequestSpecification write(){return given().contentType("application/json").cookies(csrf.cookies()).cookie("session",session).header("Origin","http://localhost:3000").header("X-CSRF-TOKEN",csrf.path("token"));}
 String register(){
  String email="trip-"+UUID.randomUUID()+"@example.test";emails.add(email);
  return given().contentType("application/json").cookies(csrf.cookies()).header("Origin","http://localhost:3000").header("X-CSRF-TOKEN",csrf.path("token"))
   .body(Map.of("email",email,"password","Long trip password 123!","passwordConfirmation","Long trip password 123!","locale","pl","acceptTerms",true,"termsVersion","local-draft-2"))
   .post("/api/v1/auth/register").then().statusCode(201).extract().cookie("session");
 }
 @BeforeEach void setup(){limiter.clear();csrf=given().get("/api/v1/auth/csrf");session=register();owner=given().cookie("session",session).get("/api/v1/me").path("userId");}
 @AfterEach void cleanup(){QuarkusTransaction.requiringNew().run(()->{
  TripLocation.delete("tripId in (select t.id from Trip t where t.organizerId = ?1)",UUID.fromString(owner));
  Trip.delete("organizerId",UUID.fromString(owner));for(String email:emails)User.delete("email",email);
 });}
 Map<String,Object> full(int v){var n=new HashMap<String,Object>();n.putAll(Map.of("version",v,"title","Trip test","itinerary","A quiet trip","lookingFor","Travel companions","contentLanguage","en","dateMode","FLEXIBLE","dateFrom","2027-06-01","dateTo","2027-06-10","durationDays",10,"targetPeople",2));n.putAll(Map.of("budgetMin",1,"budgetMax",100,"styles",List.of("trekking"),"locations",List.of(Map.of("countryCode","PL","city","Zakopane"),Map.of("countryCode","SK"))));return n;}
 @Test void lifecycleAndAccess() {
  String id=write().body(Map.of("title","Draft")).post("/api/v1/trips").then().statusCode(201).body("status",is("DRAFT")).extract().path("id");
  String url="/api/v1/trips/"+id;
  int v=given().cookie("session",session).get("/api/v1/me/trips/"+id).then().statusCode(200).body("title",is("Draft")).extract().path("version");
  given().cookie("session",session).get("/api/v1/me/trips").then().body("id",hasItem(id));
  given().get(url).then().statusCode(404);
  String a=session;session=register();
  given().cookie("session",session).get("/api/v1/me/trips/"+id).then().statusCode(404);
  write().body(full(v)).patch(url).then().statusCode(404);session=a;
  given().contentType("application/json").cookie("session",session).body(full(v)).patch(url).then().statusCode(403);
  int newer=write().body(full(v)).patch(url).then().statusCode(200).body("locations.size()",is(2)).extract().path("version");
  write().body(Map.of("version",v,"title","Stale")).patch(url).then().statusCode(409);
  given().cookie("session",session).get("/api/v1/me/trips/"+id).then().body("title",is("Trip test"));
  write().body(Map.of("version",newer)).post(url+"/publish").then().statusCode(400).body("code",is("INVALID_PROFILE_CONTACT_REQUIRED"));
  write().body(Map.of("version",0,"displayName","Organizer","age",30,"languages",List.of("pl"),"travelStyles",List.of("trekking"))).patch("/api/v1/me/profile").then().statusCode(200);
  write().body(Map.of("version",newer)).post(url+"/publish").then().statusCode(400).body("code",is("INVALID_CONTACT_REQUIRED"));
  write().body(Map.of("contactEmail","private@example.test")).put("/api/v1/me/contacts").then().statusCode(200);
  int published=write().body(Map.of("version",newer)).post(url+"/publish").then().statusCode(200).body("status",is("OPEN")).extract().path("version");
  int draft=write().body(Map.of("version",published)).post(url+"/unpublish").then().statusCode(200).body("status",is("DRAFT")).extract().path("version");
  given().get(url).then().statusCode(404);
  published=write().body(Map.of("version",draft)).post(url+"/publish").then().statusCode(200).extract().path("version");
  given().get("/api/v1/trips").then().body("items.id",hasItem(id));
  given().get(url).then().statusCode(200).body("organizer.displayName",is("Organizer")).body(not(containsString("private@example.test")));
  write().body(Map.of("version",published,"title","")).patch(url).then().statusCode(400);
  write().body(Map.of("version",published)).post(url+"/close").then().statusCode(200).body("status",is("CLOSED"));
  given().get("/api/v1/trips").then().body("items.id",not(hasItem(id)));
  given().get(url).then().statusCode(200).body("status",is("CLOSED"));
  QuarkusTransaction.requiringNew().run(()->Trip.update("moderationStatus = 'HIDDEN' where id = ?1",UUID.fromString(id)));
  given().get(url).then().statusCode(404);
  QuarkusTransaction.requiringNew().run(()->{Trip.update("moderationStatus = 'VISIBLE' where id = ?1",UUID.fromString(id));User.update("status = 'BLOCKED' where id = ?1",UUID.fromString(owner));});
  given().get(url).then().statusCode(404);
 }
 @Test void photoOnlyDraft() throws Exception {
  var image=new java.awt.image.BufferedImage(2000,8,java.awt.image.BufferedImage.TYPE_INT_RGB);
  var bytes=new java.io.ByteArrayOutputStream();javax.imageio.ImageIO.write(image,"jpeg",bytes);
  byte[] jpeg=bytes.toByteArray();
  byte[] tag="Exif\0\0GPS-test".getBytes(java.nio.charset.StandardCharsets.US_ASCII);
  bytes.reset();bytes.write(jpeg,0,2);bytes.write(new byte[]{(byte)255,(byte)225,0,(byte)(tag.length+2)});bytes.write(tag);bytes.write(jpeg,2,jpeg.length-2);
  String photo="data:image/jpeg;base64,"+Base64.getEncoder().encodeToString(bytes.toByteArray());
  var draft=write().body(Map.of("photos",List.of(photo))).post("/api/v1/trips").then().statusCode(201).extract().response();
  String url="/api/v1/trips/"+draft.path("id"),file=url+"/photos/"+draft.path("photos[0]");
  given().get(file).then().statusCode(404);
  byte[] served=given().cookie("session",session).get(file).then().statusCode(200).contentType("image/jpeg").extract().asByteArray();
  Assertions.assertEquals(1600,javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(served)).getWidth());
  Assertions.assertFalse(new String(served,java.nio.charset.StandardCharsets.ISO_8859_1).contains("GPS-test"));
  UUID photoId=UUID.fromString(draft.path("photos[0]"));
  var disk=QuarkusTransaction.requiringNew().call(()->photos.file(photoId).toPath());
  java.nio.file.Files.setLastModifiedTime(disk,java.nio.file.attribute.FileTime.from(java.time.Instant.now().minusSeconds(7200)));
  photos.clean();
  Assertions.assertTrue(java.nio.file.Files.exists(disk));
  String originalSession=session;session=register();
  given().cookie("session",session).get(file).then().statusCode(404);
  write().body(Map.of("photos",List.of(draft.path("photos[0]").toString()))).post("/api/v1/trips").then().statusCode(400);
  session=originalSession;
  UUID tripId=UUID.fromString(draft.path("id"));
  QuarkusTransaction.requiringNew().run(()->Trip.update("status='OPEN', moderationStatus='HIDDEN' where id=?1",tripId));
  given().get(file).then().statusCode(404);
  QuarkusTransaction.requiringNew().run(()->Trip.update("status='DRAFT', moderationStatus='VISIBLE' where id=?1",tripId));
  write().body(Map.of("version",(int)draft.path("version"),"title","Kept","photos",List.of())).patch(url).then().statusCode(200);
  given().cookie("session",session).get(file).then().statusCode(404);
  photos.clean();
  Assertions.assertFalse(java.nio.file.Files.exists(disk));
  write().body(Map.of("photos",Collections.nCopies(6,photo))).post("/api/v1/trips").then().statusCode(400);
  String oversized="data:image/jpeg;base64,"+Base64.getEncoder().encodeToString(new byte[5242881]);
  write().body(Map.of("photos",List.of(oversized))).post("/api/v1/trips").then().statusCode(400);
  write().body(Map.of("photos",List.of("data:image/png;base64,YWJj"))).post("/api/v1/trips").then().statusCode(400);
 }
 @Test void atomicValidationAndMassAssignment(){
  write().body(Map.of()).post("/api/v1/trips").then().statusCode(400).body("code",is("INVALID_EMPTY_DRAFT"));
  String id=write().body(Map.of("targetPeople",51)).post("/api/v1/trips").then().statusCode(201).extract().path("id");
  int v=given().cookie("session",session).get("/api/v1/me/trips/"+id).path("version");
  for(var invalid:List.of(Map.of("targetPeople",32768),Map.of("targetPeople",1),Map.of("targetPeople",2.5),Map.of("durationDays",-1),Map.of("durationDays",1.5),Map.of("budgetMin",0),Map.of("budgetMax",-1),Map.of("budgetMin",1.001),Map.of("budgetMin",100000000)))
   write().body(invalid).post("/api/v1/trips").then().statusCode(400);
  var n=full(v);n.put("locations",List.of(Map.of("countryCode","PL"),Map.of("countryCode","XX")));
  write().body(n).patch("/api/v1/trips/"+id).then().statusCode(400);
  given().cookie("session",session).get("/api/v1/me/trips/"+id).then().body("title",nullValue()).body("locations.size()",is(0)).body("version",is(v));
  n=full(v);n.put("durationDays",11);write().body(n).patch("/api/v1/trips/"+id).then().statusCode(400);
  for(String key:List.of("organizerId","status","moderationStatus","publishedAt"))write().body(Map.of(key,"OPEN")).post("/api/v1/trips").then().statusCode(400);
 }
}
