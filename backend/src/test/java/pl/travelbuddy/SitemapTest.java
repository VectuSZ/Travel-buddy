package pl.travelbuddy;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.common.mapper.TypeRef;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import pl.travelbuddy.auth.User;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

/** The public sitemap lists only visible OPEN/CLOSED trips of active organizers. */
@QuarkusTest
class SitemapTest extends ApplicationFixture {
 final List<UUID> extra=new ArrayList<>();

 UUID trip(User organizer,String status,String moderation){
  Trip t=new Trip();t.id=UUID.randomUUID();t.organizerId=organizer.id;t.title="Sitemap "+status+" Łódź";
  t.itinerary="Plan";t.lookingFor="Travelers";t.contentLanguage="en";t.dateMode="EXACT";
  t.dateFrom=LocalDate.of(2027,2,1);t.dateTo=LocalDate.of(2027,2,4);t.budgetMin=java.math.BigDecimal.ONE;t.budgetMax=java.math.BigDecimal.TEN;
  t.targetPeople=3;t.styles=new String[]{"trekking"};t.currency="PLN";t.status=status;t.moderationStatus=moderation;
  t.createdAt=t.updatedAt=Instant.now();if(!"DRAFT".equals(status))t.publishedAt=t.createdAt;if("CLOSED".equals(status))t.closedAt=t.createdAt;
  t.persist();extra.add(t.id);return t.id;
 }

 @Test void onlyPublicTripsOfActiveOrganizers(){
  UUID[] ids=new UUID[5];
  QuarkusTransaction.requiringNew().run(()->{
   ids[0]=trip(a,"CLOSED","VISIBLE");
   ids[1]=trip(a,"DRAFT","VISIBLE");
   ids[2]=trip(a,"OPEN","HIDDEN");
   ids[3]=trip(b,"OPEN","VISIBLE");
   ids[4]=trip(c,"OPEN","VISIBLE");
   User.update("status = 'BLOCKED' where id = ?1",b.id);
   User.update("status = 'DELETION_PENDING' where id = ?1",c.id);
  });
  List<Map<String,Object>> entries=given().get("/api/v1/sitemap-trips").then().statusCode(200)
   .extract().as(new TypeRef<List<Map<String,Object>>>(){});
  Set<String> listed=new HashSet<>();
  for(var e:entries){listed.add((String)e.get("id"));assertEquals(Set.of("id","slug","contentLanguage","updatedAt"),e.keySet());
   assertNotNull(e.get("slug"));assertNotEquals("null",e.get("slug"));
   if(ids[0].toString().equals(e.get("id")))assertEquals("sitemap-closed-lodz",e.get("slug"),"slug derived from title");}
  assertTrue(listed.contains(trip.toString()),"open visible trip");
  assertTrue(listed.contains(ids[0].toString()),"closed visible trip");
  assertFalse(listed.contains(ids[1].toString()),"draft");
  assertFalse(listed.contains(ids[2].toString()),"hidden by moderation");
  assertFalse(listed.contains(ids[3].toString()),"blocked organizer");
  assertFalse(listed.contains(ids[4].toString()),"organizer pending deletion");
 }

 @AfterEach void removeExtra(){QuarkusTransaction.requiringNew().run(()->{for(UUID id:extra){TripLocation.delete("tripId",id);Trip.deleteById(id);}});}
}
