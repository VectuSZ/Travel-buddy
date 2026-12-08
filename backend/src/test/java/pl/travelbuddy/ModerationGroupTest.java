package pl.travelbuddy;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import pl.travelbuddy.auth.AuthProblem;
import pl.travelbuddy.auth.User;
import pl.travelbuddy.moderation.*;
import io.quarkus.narayana.jta.QuarkusTransaction;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class ModerationGroupTest extends ApplicationFixture {
 @Inject ModerationService moderation;
 @Inject ProposalService proposals;

 @Inject pl.travelbuddy.profiles.ProfileService profiles;
 @Inject ReportChallenge challenge;
 @Inject pl.travelbuddy.auth.AccountDeletion deletion;

 @Test void removedTargetCanStillBeReviewed(){
  QuarkusTransaction.requiringNew().run(()->User.update("role='ADMIN' where id=?1",d.id));
  var input=json.createObjectNode().put("targetUserId",b.id.toString()).put("targetUrl","/profiles/"+b.id)
    .put("category","OTHER").put("description","Review profile").put("goodFaith",true).put("token",challenge.issue());
  var id=moderation.report(c,input);
  try{
   assertThrows(AuthProblem.class,()->moderation.act(d,d.id,"block",json.createObjectNode().put("reason","Self")));
   QuarkusTransaction.requiringNew().run(()->User.update("status='DELETION_PENDING' where id=?1",b.id));
   deletion.erase(b.id);
   var row=moderation.list(d,"OPEN").stream().filter(r->r.id().equals(id)).findFirst().orElseThrow();
   assertNull(row.targetUserId());
   assertNull(row.targetTripId());
   assertEquals("[removed]",row.targetUrl());
   var decision=json.createObjectNode().put("status","DISMISSED").put("reason","Target removed");
   assertEquals("DISMISSED",moderation.resolve(d,id,decision).status());
   assertThrows(AuthProblem.class,()->moderation.resolve(d,id,decision));
  }finally{
   QuarkusTransaction.requiringNew().run(()->{ModerationAction.delete("reportId",id);Report.deleteById(id);});
  }
 }
 @Test void moderationPreservesApplicationsAndRevokesGroupAccess() throws java.io.IOException {
  QuarkusTransaction.requiringNew().run(()->User.update("role='ADMIN' where id=?1",d.id));
  var image=new java.awt.image.BufferedImage(2,2,java.awt.image.BufferedImage.TYPE_INT_RGB);
  var bytes=new java.io.ByteArrayOutputStream();
  javax.imageio.ImageIO.write(image,"jpeg",bytes);
  String upload="data:image/jpeg;base64,"+java.util.Base64.getEncoder().encodeToString(bytes.toByteArray());
  var edit=json.createObjectNode().put("version",trips.mine(a,trip).version());
  edit.putArray("photos").add(upload);
  String tripImage="/api/v1/trips/"+trip+"/photos/"+trips.patch(a,trip,edit).photos()[0];
  edit.put("version",profiles.me(b).profile().version());
  String avatar="/api/v1/profiles/"+b.id+"/photos/"+profiles.patch(b,edit).profile().photo();
  var bSession=QuarkusTransaction.requiringNew().call(()->sessions.create(User.findById(b.id)));
  io.restassured.RestAssured.given().get(avatar).then().statusCode(200);
  io.restassured.RestAssured.given().get(tripImage).then().statusCode(200);
  var accepted=apply(b);
  var pending=apply(c);
  service.decide(a,accepted.id(),"accept");
  var reason=json.createObjectNode().put("reason","Stage 6 group review");
  try{
   trips.patch(a,trip,json.createObjectNode().put("version",trips.mine(a,trip).version()).put("title","Proposed route"));
   var revision=proposals.read(b,trip).revision();
   moderation.act(d,trip,"hide",reason);
   io.restassured.RestAssured.given().get(tripImage).then().statusCode(404);
   io.restassured.RestAssured.given().get("/api/v1/trips/"+trip+"/participants").then().statusCode(404);
   io.restassured.RestAssured.given().cookie("session",bSession).get("/api/v1/me/notifications").then().statusCode(200).body("[0].title",org.hamcrest.Matchers.is("Test"));
   assertTrue(QuarkusTransaction.requiringNew().call(()->trips.mine(b)).isEmpty());
   assertEquals("ORGANIZER",trips.mine(a).getFirst().role());
   assertThrows(AuthProblem.class,()->service.group(a,trip,false));
   assertThrows(AuthProblem.class,()->proposals.read(b,trip));
   assertEquals("PENDING",service.mine(c).getFirst().status());
   moderation.act(d,trip,"unhide",reason);
   assertEquals("PARTICIPANT",QuarkusTransaction.requiringNew().call(()->trips.mine(b)).getFirst().role());
   assertEquals(2,service.group(b,trip,false).members().size());
   var restored=proposals.read(b,trip);
   assertThrows(AuthProblem.class,()->proposals.decide(b,trip,revision,"approve"));
   System.out.println("Stage 6 restored proposal: same revision="+revision.equals(restored.revision())+
    ", base="+restored.baseVersion()+", trip version="+trips.mine(a,trip).version());
   moderation.act(d,b.id,"block",reason);
   io.restassured.RestAssured.given().get(avatar).then().statusCode(404);
   io.restassured.RestAssured.given().cookie("session",bSession).get("/api/v1/me/notifications").then().statusCode(401);
   assertNull(proposals.read(a,trip));
   assertEquals(1,service.participants(trip).size());
   assertEquals(1,service.group(a,trip,false).members().size());
   assertThrows(AuthProblem.class,()->service.contacts(a,trip,b.id));
   // Remark 9: the blocked participant's seat is released and they no longer vote.
   assertEquals(2,QuarkusTransaction.requiringNew().call(()->service.remainingPlaces(Trip.findById(trip))).longValue());
   trips.patch(a,trip,json.createObjectNode().put("version",trips.mine(a,trip).version()).put("title","While blocked"));
   assertNull(proposals.read(a,trip),"without other members the organizer edits directly");
   moderation.act(d,b.id,"unblock",reason);
   assertEquals(1,service.participants(trip).size(),"unblocking does not restore membership");
   assertEquals(pending.id(),service.mine(c).getFirst().id());
  }finally{
   QuarkusTransaction.requiringNew().run(()->ModerationAction.delete("adminId",d.id));
  }
 }
}
