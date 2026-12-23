package pl.travelbuddy;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.narayana.jta.QuarkusTransaction;
import jakarta.inject.Inject;
import org.junit.jupiter.api.*;
import pl.travelbuddy.auth.*;
import pl.travelbuddy.profiles.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import java.time.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
@QuarkusTest
class ApplicationServiceTest extends ApplicationFixture {
 @Inject ProposalService proposals;
 @Test void relationshipWithdrawalAndTerms(){
  var ab=apply(b);var ac=apply(c);service.decide(a,ab.id(),"accept");service.decide(a,ac.id(),"accept");
  assertNotNull(service.contacts(b,trip,a.id).contactEmail());assertNotNull(service.contacts(a,trip,b.id).contactEmail());
  assertThrows(AuthProblem.class,()->service.contacts(b,trip,c.id));
  assertEquals(3,service.participants(trip).size());
  service.decide(b,ab.id(),"withdraw");assertThrows(AuthProblem.class,()->service.contacts(b,trip,a.id));assertEquals(2,service.participants(trip).size());
  int version=trips.mine(a,trip).version();
  trips.patch(a,trip,json.createObjectNode().put("version",version).put("budgetMax",20));
  assertEquals(10,trips.mine(a,trip).budgetMax().intValue());
  version=trips.mine(a,trip).version();
  trips.patch(a,trip,json.createObjectNode().put("version",version).put("itinerary","Updated description"));
  var ad=apply(d);
  int current=trips.mine(a,trip).version();
  trips.transition(a,trip,json.createObjectNode().put("version",current),false);
  assertEquals("REJECTED",service.mine(d).getFirst().status());
  assertNotNull(service.contacts(c,trip,a.id).contactEmail());
  assertThrows(AuthProblem.class,()->service.decide(a,ad.id(),"accept"));
  QuarkusTransaction.requiringNew().run(()->Trip.update("moderationStatus='HIDDEN' where id=?1",trip));
  assertThrows(AuthProblem.class,()->service.contacts(c,trip,a.id));
  QuarkusTransaction.requiringNew().run(()->{Trip.update("moderationStatus='VISIBLE' where id=?1",trip);User.update("status='BLOCKED' where id=?1",a.id);});
  assertThrows(AuthProblem.class,()->service.contacts(c,trip,a.id));
 }
 @Test void unpublishApplicationRace() throws Exception {
  int version=trips.mine(a,trip).version();
  try(var pool=Executors.newFixedThreadPool(2)){
   var start=new CountDownLatch(1);
   var unpublish=pool.submit(()->{start.await();try{trips.unpublish(a,trip,json.createObjectNode().put("version",version));return true;}catch(AuthProblem e){assertEquals(409,e.status);return false;}});
   var application=pool.submit(()->{start.await();try{apply(b);return true;}catch(AuthProblem e){assertEquals(404,e.status);return false;}});
   start.countDown();
   assertNotEquals(unpublish.get(10,TimeUnit.SECONDS),application.get(10,TimeUnit.SECONDS));
   assertEquals(unpublish.get()?"DRAFT":"OPEN",trips.mine(a,trip).status());
  }
 }
 @Test void lastPlaceRace() throws Exception {
  QuarkusTransaction.requiringNew().run(()->Trip.update("targetPeople=2 where id=?1",trip));
  var ab=apply(b);var ac=apply(c);
  try(var pool=Executors.newFixedThreadPool(2)){
   var latch=new CountDownLatch(1);
   java.util.function.Function<UUID,Callable<Boolean>> call=id->()->{latch.await();try{service.decide(a,id,"accept");return true;}catch(AuthProblem e){assertEquals(409,e.status);assertEquals("TRIP_FULL",e.code);return false;}};
   var one=pool.submit(call.apply(ab.id()));var two=pool.submit(call.apply(ac.id()));latch.countDown();
   assertNotEquals(one.get(10,TimeUnit.SECONDS),two.get(10,TimeUnit.SECONDS));
  }
  assertEquals(2,service.participants(trip).size());
 }
 @Test void retryAndConsent(){
  var attempt=apply(b);service.decide(b,attempt.id(),"withdraw");
  var next=apply(b);assertNotEquals(next.id(),attempt.id());
  service.decide(a,next.id(),"accept");
  var second=apply(c);service.decide(a,second.id(),"accept");
  service.group(b,trip,true);
  assertNull(service.group(b,trip,false).members().stream().filter(m->m.profile().userId().equals(c.id)).findFirst().orElseThrow().contacts());
  service.group(c,trip,true);
  assertNotNull(service.group(b,trip,false).members().stream().filter(m->m.profile().userId().equals(c.id)).findFirst().orElseThrow().contacts());
  service.decide(b,next.id(),"withdraw");assertThrows(AuthProblem.class,()->apply(b));assertThrows(AuthProblem.class,()->service.group(b,trip,false));
 }
 UUID propose(String title){
  int version=trips.mine(a,trip).version();
  trips.patch(a,trip,json.createObjectNode().put("version",version).put("title",title));return proposals.read(a,trip).revision();
 }
 @Test void proposalLifecycle(){
  var ab=apply(b);var ac=apply(c);var ad=apply(d);
  service.decide(a,ab.id(),"accept");service.decide(a,ac.id(),"accept");
  UUID revision=propose("New");assertThrows(AuthProblem.class,()->service.decide(a,ad.id(),"accept"));
  proposals.decide(b,trip,revision,"approve");assertEquals("Test",trips.mine(a,trip).title());
  UUID updated=propose("Updated");assertThrows(AuthProblem.class,()->proposals.decide(c,trip,revision,"approve"));
  proposals.decide(c,trip,updated,"approve");assertEquals("Test",trips.mine(a,trip).title());
  proposals.decide(b,trip,updated,"approve");assertEquals("Updated",trips.mine(a,trip).title());
  proposals.decide(c,trip,propose("Rejected"),"decline");assertEquals("Updated",trips.mine(a,trip).title());
  proposals.decide(a,trip,propose("Cancelled"),"cancel");assertNull(proposals.read(a,trip));
  propose("Invalidated");service.decide(b,ab.id(),"withdraw");assertNull(proposals.read(a,trip));
  var kinds=io.restassured.RestAssured.given().cookie("session",session(c)).get("/api/v1/me/notifications").jsonPath().getList("kind");
  assertTrue(kinds.containsAll(List.of("proposed","approved","declined","cancelled","invalidated")));
  assertEquals(2,QuarkusTransaction.requiringNew().call(()->((Number)Trip.getEntityManager()
    .createNativeQuery("SELECT count(*) FROM {h-schema}trip_vote_history WHERE revision=:revision AND decision='approve'")
    .setParameter("revision",updated).getSingleResult()).intValue()));
  service.decide(c,ac.id(),"withdraw");
  int version=trips.mine(a,trip).version();assertEquals("Direct",trips.patch(a,trip,json.createObjectNode().put("version",version).put("title","Direct")).title());
 }
 @Test void proposalGalleryAndRouteStayPrivateUntilApproval() throws Exception {
  var pixels=new java.awt.image.BufferedImage(2,2,java.awt.image.BufferedImage.TYPE_INT_RGB);
  var bytes=new java.io.ByteArrayOutputStream();
  javax.imageio.ImageIO.write(pixels,"jpeg",bytes);
  String upload="data:image/jpeg;base64,"+Base64.getEncoder().encodeToString(bytes.toByteArray());
  var original=json.createObjectNode().put("version",trips.mine(a,trip).version());
  var gallery=original.putArray("photos");
  for(int index=0;index<5;index++)gallery.add(upload);
  trips.patch(a,trip,original);
  var application=apply(b);
  service.decide(a,application.id(),"accept");
  var payload=json.createObjectNode().put("version",trips.mine(a,trip).version()).put("dateTo","2027-01-05").put("budgetMax",45);
  payload.putArray("locations").addObject().put("countryCode","SK").put("city","Poprad");
  payload.putArray("photos").add(upload);
  trips.patch(a,trip,payload);
  var preview=proposals.read(b,trip);
  String photo=preview.proposed().path("photos").get(0).asText();
  String url="/api/v1/trips/"+trip;
  io.restassured.RestAssured.given().get(url+"/photos/"+photo).then().statusCode(404);
  io.restassured.RestAssured.given().get(url+"/proposal/photos/"+photo).then().statusCode(401);
  String session=QuarkusTransaction.requiringNew().call(()->sessions.create(User.findById(b.id)));
  io.restassured.RestAssured.given().cookie("session",session).get(url+"/proposal/photos/"+photo).then().statusCode(200).header("Cache-Control","private, no-store");
  var replacement=(com.fasterxml.jackson.databind.node.ObjectNode)preview.proposed().deepCopy();
  replacement.put("version",preview.baseVersion()).put("targetPeople",4).put("title","Revision with existing photo");
  trips.patch(a,trip,replacement);
  assertEquals(3,trips.mine(a,trip).targetPeople().intValue());
  var current=proposals.read(b,trip);
  assertNotEquals(preview.revision(),current.revision());
  proposals.decide(b,trip,current.revision(),"approve");
  var accepted=trips.mine(a,trip);
  assertEquals(4,accepted.targetPeople().intValue());
  assertEquals("SK",accepted.locations().getFirst().countryCode());
  assertEquals(45,accepted.budgetMax().intValue());
  assertEquals(LocalDate.of(2027,1,5),accepted.dateTo());
  io.restassured.RestAssured.given().get(url+"/photos/"+photo).then().statusCode(200);
 }
 String session(User u){
  return QuarkusTransaction.requiringNew().call(()->sessions.create(User.findById(u.id)));
 }
 @Test void capacityNotificationsAndMembership(){
  var ab=apply(b);var ac=apply(c);var ad=apply(d);
  service.decide(a,ab.id(),"accept");service.decide(a,ac.id(),"accept");
  assertEquals("PARTICIPANT",trips.mine(b).getFirst().role());
  assertTrue(trips.mine(d).isEmpty());
  assertEquals("ORGANIZER",trips.mine(a).getFirst().role());
  String token=session(b),out=session(d),inbox="/api/v1/me/notifications";
  io.restassured.RestAssured.given().get(inbox).then().statusCode(401);
  for(String action:List.of("decline","approve")){
   trips.patch(a,trip,json.createObjectNode().put("version",trips.mine(a,trip).version()).put("targetPeople",4));
   var rev=proposals.read(b,trip).revision();
   assertFalse(proposals.read(b,trip).voted());
   proposals.decide(b,trip,rev,"approve");
   assertTrue(proposals.read(b,trip).voted());
   assertEquals(1,proposals.read(a,trip).voters().stream().filter(ProposalService.Voter::approved).count());
   assertThrows(AuthProblem.class,()->proposals.decide(b,trip,rev,"decline"));
   assertThrows(AuthProblem.class,()->service.decide(a,ad.id(),"accept"));
   assertEquals(3,trips.mine(a,trip).targetPeople().intValue());
   proposals.decide(c,trip,rev,action);
   if(action.equals("decline"))assertThrows(AuthProblem.class,()->service.decide(a,ad.id(),"accept"));
  }
  var inboxB=io.restassured.RestAssured.given().cookie("session",token).get(inbox);
  assertEquals(List.of("approved","proposed","declined","proposed","application_accepted"),inboxB.jsonPath().getList("kind"));
  var csrf=io.restassured.RestAssured.given().get("/api/v1/auth/csrf");
  var notice=inboxB.jsonPath().getLong("[0].id");
  for(String reader:List.of(out,token)){
   io.restassured.RestAssured.given().cookie("session",reader).cookies(csrf.cookies()).header("Origin","http://localhost:3000")
    .header("X-CSRF-TOKEN",csrf.path("token")).post(inbox+"/"+notice+"/read").then().statusCode(204);
   assertEquals(reader.equals(out),io.restassured.RestAssured.given().cookie("session",token).get(inbox).jsonPath().getBoolean("[0].unread"));
  }
  io.restassured.RestAssured.given().cookie("session",token).cookies(csrf.cookies()).header("Origin","http://localhost:3000")
   .header("X-CSRF-TOKEN",csrf.path("token")).post(inbox+"/read-all").then().statusCode(204);
  assertFalse(io.restassured.RestAssured.given().cookie("session",token).get(inbox).jsonPath().getList("unread").contains(true));
  assertTrue(io.restassured.RestAssured.given().cookie("session",out).get(inbox).jsonPath().getList("kind").isEmpty());
  service.decide(a,ad.id(),"accept");service.decide(d,ad.id(),"withdraw");
  assertTrue(trips.mine(d).isEmpty());assertEquals("WITHDRAWN",service.mine(d).getFirst().status());
  trips.patch(a,trip,json.createObjectNode().put("version",trips.mine(a,trip).version()).put("targetPeople",3));
  assertNull(proposals.read(a,trip));assertEquals(3,trips.mine(a,trip).targetPeople().intValue());
 }
 @Test void concurrentVotesAndCapacity() throws Exception {
  var ab=apply(b);var ac=apply(c);service.decide(a,ab.id(),"accept");service.decide(a,ac.id(),"accept");
  int version=trips.mine(a,trip).version();
  assertThrows(AuthProblem.class,()->trips.patch(a,trip,json.createObjectNode().put("version",version).put("targetPeople",2)));
  UUID revision=propose("Unanimous");
  try(var pool=Executors.newFixedThreadPool(2)){
   var start=new CountDownLatch(1);
   var votes=List.of(b,c).stream().map(user->pool.submit(()->{start.await();proposals.decide(user,trip,revision,"approve");return true;})).toList();
   start.countDown();for(var vote:votes)assertTrue(vote.get(10,TimeUnit.SECONDS));
  }
  assertEquals("Unanimous",trips.mine(a,trip).title());assertNull(proposals.read(a,trip));
 }
 @Test void privateHttpContract(){
  var ab=apply(b);service.decide(a,ab.id(),"accept");
  String token=QuarkusTransaction.requiringNew().call(()->sessions.create(User.findById(b.id)));
  var response=io.restassured.RestAssured.given().cookie("session",token).get("/api/v1/trips/"+trip+"/contacts/"+a.id);
  assertEquals(200,response.statusCode());assertEquals("private, no-store",response.header("Cache-Control"));
  assertEquals(Set.of("contactEmail","instagramHandle","whatsappE164"),response.jsonPath().getMap("").keySet());
  io.restassured.RestAssured.given().cookie("session",token).contentType("application/json").body("{}").post("/api/v1/applications/"+ab.id()+"/withdraw").then().statusCode(403);
  String publicJson=io.restassured.RestAssured.given().get("/api/v1/trips/"+trip+"/participants").asString();
  assertFalse(publicJson.contains("private-"));assertFalse(publicJson.contains("Private application message"));
  service.decide(b,ab.id(),"withdraw");
  io.restassured.RestAssured.given().cookie("session",token).get("/api/v1/trips/"+trip+"/contacts/"+a.id).then().statusCode(403);
 }
 @Test void rejectionAndAuthorization(){
  var ab=apply(b);
  assertThrows(AuthProblem.class,()->service.decide(c,ab.id(),"accept"));
  assertThrows(AuthProblem.class,()->service.incoming(c,trip));
  assertThrows(AuthProblem.class,()->apply(b));
  assertThrows(AuthProblem.class,()->apply(a));
  service.decide(a,ab.id(),"reject");assertThrows(AuthProblem.class,()->apply(b));
  assertEquals("TRIP_HAS_APPLICATIONS",assertThrows(AuthProblem.class,()->trips.unpublish(a,trip,json.createObjectNode().put("version",trips.mine(a,trip).version()))).code);
  assertThrows(AuthProblem.class,()->service.contacts(b,trip,a.id));
  assertThrows(AuthProblem.class,()->service.decide(b,ab.id(),"withdraw"));
 }
}
