package pl.travelbuddy;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.*;
import pl.travelbuddy.auth.*;
import pl.travelbuddy.moderation.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.*;
import java.util.concurrent.*;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

/** Stage 6 acceptance remarks 4, 7, 8, 9 and 12. */
@QuarkusTest
class ModerationRemarksTest extends ApplicationFixture {
 @Inject ModerationService moderation;
 @Inject ProposalService proposals;
 @Inject ReportChallenge challenge;

 @BeforeEach void administrator(){QuarkusTransaction.requiringNew().run(()->User.update("role='ADMIN' where id=?1",d.id));d.role="ADMIN";}
 @AfterEach void removeModeration(){QuarkusTransaction.requiringNew().run(()->{
  var users=List.of(a.id,b.id,c.id,d.id);
  ModerationAction.delete("adminId = ?1 or targetTripId = ?2 or targetUserId in ?3",d.id,trip,users);
  Report.delete("targetTripId = ?1 or targetUserId in ?2 or reporterId in ?2",trip,users);
 });}

 ObjectNode reason(){return json.createObjectNode().put("reason","Remark test");}
 ObjectNode userReport(User target){return json.createObjectNode().put("targetUserId",target.id.toString()).put("targetUrl","/profiles/"+target.id)
  .put("category","OTHER").put("description","Profile review").put("goodFaith",true).put("token",challenge.issue());}
 ObjectNode tripReport(){return json.createObjectNode().put("targetTripId",trip.toString()).put("targetUrl","/trips/"+trip)
  .put("category","SPAM").put("description","Trip review").put("goodFaith",true).put("token",challenge.issue());}
 long audits(){return QuarkusTransaction.requiringNew().call(()->ModerationAction.count("adminId",d.id));}
 String session(User u){return QuarkusTransaction.requiringNew().call(()->sessions.create(User.findById(u.id)));}
 String status(UUID application){return QuarkusTransaction.requiringNew().call(()->TripApplication.<TripApplication>findById(application).status);}
 long remaining(){return QuarkusTransaction.requiringNew().call(()->service.remainingPlaces(Trip.findById(trip)));}

 @Test void actionsRequireMatchingTargetState(){
  for(var call:List.<Runnable>of(()->moderation.act(d,trip,"unhide",reason()),()->moderation.act(d,b.id,"unblock",reason()))){
   var e=assertThrows(AuthProblem.class,call::run);assertEquals(409,e.status);assertEquals("TARGET_STATE",e.code);
  }
  moderation.act(d,trip,"hide",reason());moderation.act(d,b.id,"block",reason());
  long before=audits();
  for(var call:List.<Runnable>of(()->moderation.act(d,trip,"hide",reason()),()->moderation.act(d,b.id,"block",reason()))){
   var e=assertThrows(AuthProblem.class,call::run);assertEquals("TARGET_STATE",e.code);
  }
  assertEquals(before,audits(),"rejected transitions must not write audit entries");
  moderation.act(d,trip,"unhide",reason());moderation.act(d,b.id,"unblock",reason());
  assertEquals(before+2,audits());
 }

 @Test void administratorsCannotBeReported(){
  long before=QuarkusTransaction.requiringNew().call(()->Report.count("targetUserId",d.id));
  for(User reporter:Arrays.asList(null,b)){
   var input=userReport(d);if(reporter==null)input.put("reporterName","Guest").put("reporterEmail","guest@example.test");
   var e=assertThrows(AuthProblem.class,()->moderation.report(reporter,input));
   assertEquals(403,e.status);assertEquals("REPORT_TARGET_FORBIDDEN",e.code);
  }
  assertEquals(before,QuarkusTransaction.requiringNew().call(()->Report.count("targetUserId",d.id)));
  given().get("/api/v1/profiles/"+d.id).then().statusCode(200).body("moderator",is(true));
  given().get("/api/v1/profiles/"+b.id).then().statusCode(200).body("moderator",is(false));
 }

 @Test void adminSeesReporterAndFiltersSeparateReportAndTargetState(){
  UUID guest=moderation.report(null,tripReport().put("reporterName","Guest Six").put("reporterEmail","guest-six@example.test"));
  UUID logged=moderation.report(c,userReport(b));
  var all=moderation.list(d,"ALL","ALL","ALL");
  var g=all.stream().filter(v->v.id().equals(guest)).findFirst().orElseThrow().reporter();
  assertEquals("GUEST",g.kind());assertEquals("Guest Six",g.name());assertEquals("guest-six@example.test",g.email());
  var u=all.stream().filter(v->v.id().equals(logged)).findFirst().orElseThrow().reporter();
  assertEquals("USER",u.kind());assertEquals(c.id,u.userId());assertEquals("Traveler",u.name());assertNull(u.email());

  assertTrue(moderation.list(d,"TRIP","OPEN","ALL").stream().allMatch(v->v.targetTripId()!=null));
  assertTrue(moderation.list(d,"USER","OPEN","ALL").stream().anyMatch(v->v.id().equals(logged)));
  assertTrue(moderation.list(d,"TRIP","OPEN","HIDDEN").stream().noneMatch(v->v.id().equals(guest)));
  moderation.act(d,trip,"hide",reason());
  moderation.resolve(d,guest,reason().put("status","RESOLVED"));
  assertTrue(moderation.list(d,"TRIP","RESOLVED","HIDDEN").stream().anyMatch(v->v.id().equals(guest)));
  assertTrue(moderation.list(d,"TRIP","OPEN","HIDDEN").stream().noneMatch(v->v.id().equals(guest)));
  moderation.act(d,b.id,"block",reason());
  assertTrue(moderation.list(d,"USER","ALL","BLOCKED").stream().anyMatch(v->v.id().equals(logged)));
  assertTrue(moderation.list(d,"USER","ALL","ACTIVE").stream().noneMatch(v->v.id().equals(logged)));
  assertThrows(AuthProblem.class,()->moderation.list(d,"USER","OPEN","HIDDEN"));
  assertThrows(AuthProblem.class,()->moderation.list(d,"TRIP","OPEN","BLOCKED"));

  String admin=session(d);
  given().cookie("session",admin).queryParam("type","TRIP").queryParam("status","ALL").get("/api/v1/admin/reports")
   .then().statusCode(200).header("Cache-Control",containsString("no-store")).body(containsString("guest-six@example.test"));
  given().cookie("session",session(c)).get("/api/v1/admin/reports").then().statusCode(403).body(not(containsString("guest-six")));
  moderation.act(d,trip,"unhide",reason());
  given().get("/api/v1/trips/"+trip).then().statusCode(200).body(not(containsString("guest-six"))).body(not(containsString("Guest Six")));
 }

 @Test void blockedParticipantLeavesTripAndIsNotRestored(){
  var accepted=apply(b);service.decide(a,accepted.id(),"accept");
  var pending=apply(c);
  assertEquals(1,remaining());
  trips.patch(a,trip,json.createObjectNode().put("version",trips.mine(a,trip).version()).put("title","Proposed"));
  assertNotNull(proposals.read(a,trip));

  moderation.act(d,b.id,"block",reason());
  assertEquals("REMOVED",status(accepted.id()));
  assertEquals(2,remaining(),"the seat is released");
  assertNull(proposals.read(a,trip),"the running proposal is invalidated");
  assertEquals(1,service.participants(trip).size());
  assertTrue(service.incoming(a,trip).stream().noneMatch(v->v.applicantId().equals(b.id)));

  moderation.act(d,c.id,"block",reason());
  assertEquals("REMOVED",status(pending.id()));
  assertTrue(service.incoming(a,trip).isEmpty(),"pending applications of blocked users disappear from the organizer panel");

  moderation.act(d,b.id,"unblock",reason());
  assertEquals("REMOVED",status(accepted.id()),"unblocking does not restore membership");
  assertEquals(1,service.participants(trip).size());
  var again=apply(b);
  assertEquals("PENDING",again.status());
  assertEquals("REMOVED",service.mine(b).stream().filter(v->v.id().equals(accepted.id())).findFirst().orElseThrow().status());
 }

 @Test void blockRacesWithAcceptingTheLastSeat() throws Exception {
  QuarkusTransaction.requiringNew().run(()->Trip.update("targetPeople=2 where id=?1",trip));
  var pending=apply(c);
  try(var pool=Executors.newFixedThreadPool(2)){
   var start=new CountDownLatch(1);
   var accept=pool.submit(()->{start.await();try{service.decide(a,pending.id(),"accept");return true;}catch(AuthProblem e){assertEquals(404,e.status);return false;}});
   var block=pool.submit(()->{start.await();moderation.act(d,c.id,"block",reason());return true;});
   start.countDown();
   accept.get(15,TimeUnit.SECONDS);block.get(15,TimeUnit.SECONDS);
  }
  assertEquals("REMOVED",status(pending.id()));
  assertEquals(1,remaining(),"the seat is free whichever transaction won");
  assertEquals(1,service.participants(trip).size());
 }

 @Test void blockRacesWithTheDecidingVote() throws Exception {
  var ab=apply(b);service.decide(a,ab.id(),"accept");
  var ac=apply(c);service.decide(a,ac.id(),"accept");
  trips.patch(a,trip,json.createObjectNode().put("version",trips.mine(a,trip).version()).put("title","Unanimous"));
  var revision=proposals.read(b,trip).revision();
  proposals.decide(c,trip,revision,"approve");
  try(var pool=Executors.newFixedThreadPool(2)){
   var start=new CountDownLatch(1);
   var vote=pool.submit(()->{start.await();try{proposals.decide(b,trip,revision,"approve");return true;}catch(AuthProblem e){assertEquals(409,e.status);return false;}});
   var block=pool.submit(()->{start.await();moderation.act(d,c.id,"block",reason());return true;});
   start.countDown();
   boolean voted=vote.get(15,TimeUnit.SECONDS);block.get(15,TimeUnit.SECONDS);
   String title=trips.mine(a,trip).title();
   assertEquals(voted?"Unanimous":"Test",title,"either the vote completed before the block, or the block invalidated the proposal");
  }
  assertNull(proposals.read(a,trip));
  assertEquals("REMOVED",status(ac.id()));
  assertEquals("ACCEPTED",status(ab.id()));
 }
}
