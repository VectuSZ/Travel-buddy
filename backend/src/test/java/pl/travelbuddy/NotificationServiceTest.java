package pl.travelbuddy;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.narayana.jta.QuarkusTransaction;
import jakarta.inject.Inject;
import org.junit.jupiter.api.*;
import pl.travelbuddy.auth.User;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
@QuarkusTest
class NotificationServiceTest extends ApplicationFixture {
 @Inject NotificationService notifications;
 long count(User u){return QuarkusTransaction.requiringNew().call(()->((Number)Trip.getEntityManager()
  .createNativeQuery("SELECT count(*) FROM {h-schema}notifications WHERE recipient=:u").setParameter("u",u.id).getSingleResult()).longValue());}
 @Test void recordsOnceAndSkipsInactiveRecipients(){
  UUID event=UUID.randomUUID();
  assertTrue(QuarkusTransaction.requiringNew().call(()->notifications.notify(b.id,trip,event,"trip_updated")));
  assertFalse(QuarkusTransaction.requiringNew().call(()->notifications.notify(b.id,trip,event,"trip_updated")));
  assertTrue(QuarkusTransaction.requiringNew().call(()->notifications.notify(b.id,trip,event,"trip_cancelled")));
  assertEquals(2,count(b));
  QuarkusTransaction.requiringNew().run(()->{User blocked=User.findById(c.id);blocked.status="BLOCKED";});
  assertFalse(QuarkusTransaction.requiringNew().call(()->notifications.notify(c.id,trip,event,"trip_updated")));
  assertEquals(0,count(c));
  assertFalse(QuarkusTransaction.requiringNew().call(()->notifications.notify(d.id,UUID.randomUUID(),event,"trip_updated")));
 }
 @Test void rejectsUnknownKindFormatAndMissingTransaction(){
  assertThrows(IllegalArgumentException.class,()->QuarkusTransaction.requiringNew().call(()->notifications.notify(b.id,trip,UUID.randomUUID(),"Bad Kind")));
  assertThrows(RuntimeException.class,()->notifications.notify(b.id,trip,UUID.randomUUID(),"trip_updated"));
  assertEquals(0,count(b));
 }
}
