package pl.travelbuddy;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.narayana.jta.QuarkusTransaction;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import pl.travelbuddy.auth.*;
import pl.travelbuddy.profiles.*;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
@io.quarkus.test.junit.TestProfile(AccountDeletionTest.Isolated.class)
class AccountDeletionTest extends ApplicationFixture {
 public static class Isolated implements io.quarkus.test.junit.QuarkusTestProfile {
  public java.util.Set<Class<?>> getEnabledAlternatives(){return java.util.Set.of(TestDataClock.class);}
  public java.util.Map<String,String> getConfigOverrides() { return java.util.Map.of("quarkus.flyway.schemas","privacy_test","quarkus.hibernate-orm.database.default-schema","privacy_test"); }
 }
 @org.junit.jupiter.api.BeforeEach void clockSetup(){TestDataClock.value=null;}
 @Inject AccountDeletion deletion;
 @Inject Passwords passwords;
 @Inject DataRetention retention;
 @Inject PhotoStore photoStore;
 java.nio.file.Path attachPhoto(boolean avatar) throws java.io.IOException {
  var path=QuarkusTransaction.requiringNew().call(()->{
   String sample="data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAIAAAACCAIAAAD91JpzAAAAEElEQVR4nGP4z8AARAwQCgAf7gP9i18U1AAAAABJRU5ErkJggg==";
   var ids=photoStore.replace(json.createArrayNode().add(sample),new java.util.UUID[0],1);
   if(avatar)TravelerProfile.<TravelerProfile>findById(a.id).photo=ids[0];
   else Trip.<Trip>findById(trip).photos=ids;
   return photoStore.file(ids[0]).toPath();
  });
  java.nio.file.Files.setLastModifiedTime(path,java.nio.file.attribute.FileTime.from(Instant.now().minusSeconds(7200)));
  return path;
 }
 String confirm(User user) {
  String token=QuarkusTransaction.requiringNew().call(()-> {
   User current=User.findById(user.id);current.passwordHash=passwords.hash("deletion-test-password");
   User.getEntityManager().flush(); return sessions.create(current);
  });
  deletion.confirmPassword(token,"deletion-test-password");return token;
 }
 @Test void participantDeletionRevokesAllSessionsAndKeepsOtherTrip() {
  var application=apply(b);service.decide(a,application.id(),"accept");
  String token=confirm(b),second=confirm(b);
  deletion.request(token);
  assertThrows(AuthProblem.class,()->sessions.require(token));
  assertThrows(AuthProblem.class,()->sessions.require(second));
  assertThrows(AuthProblem.class,()->service.contacts(a,trip,b.id));
  assertThrows(AuthProblem.class,()->service.decide(a,application.id(),"accept"));
  deletion.erase(b.id);deletion.erase(b.id);
  QuarkusTransaction.requiringNew().run(()-> {
   assertNull(User.findById(b.id)); assertNull(TravelerProfile.findById(b.id));assertNull(ProfileContacts.findById(b.id));
   assertEquals(0,TripApplication.count("applicantId",b.id));assertNotNull(Trip.findById(trip));
   assertEquals(0,Session.count("user.id",b.id));assertEquals(0,AuthIdentity.count("user.id",b.id));assertEquals(0,AuthToken.count("user.id",b.id));
  });
 }
 @Test void organizerDeletionRemovesDependenciesAndDurableJob() throws Exception {
  var avatar=attachPhoto(true);var cover=attachPhoto(false);
  apply(b);apply(c);String token=confirm(a);deletion.request(token);
  assertTrue(retention.jobs().contains(a.id));
  assertThrows(AuthProblem.class,()->trips.patch(a,trip,json.createObjectNode().put("version",0).put("title","Changed")));
  deletion.erase(a.id);
  QuarkusTransaction.requiringNew().run(()-> {
   assertNull(User.findById(a.id));assertNull(Trip.findById(trip));
   assertEquals(0,TripLocation.count("tripId",trip));assertEquals(0,TripApplication.count("tripId",trip));
   assertNotNull(User.findById(b.id));assertNotNull(User.findById(c.id));
  });
  photoStore.clean();assertFalse(java.nio.file.Files.exists(avatar));assertFalse(java.nio.file.Files.exists(cover));
  assertFalse(retention.jobs().contains(a.id));assertTrue(service.mine(b).isEmpty());
 }
 @Test void failedTransactionRetainsJobAndMinimizesModeration() {
  java.util.UUID report=java.util.UUID.randomUUID(),action=java.util.UUID.randomUUID();
  QuarkusTransaction.requiringNew().run(()-> {
   var em=User.getEntityManager();
   em.createNativeQuery("INSERT INTO {h-schema}reports(id,reporter_id,target_user_id,target_url,category,description,good_faith,status,created_at,updated_at,resolved_at,resolution_reason,reporter_email) VALUES (:r,:u,:u,'/private','OTHER','private text',true,'RESOLVED',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,'private reason','private@example.test')").setParameter("r",report).setParameter("u",b.id).executeUpdate();
   em.createNativeQuery("INSERT INTO {h-schema}moderation_actions(id,report_id,target_user_id,action,reason,created_at) VALUES (:a,:r,:u,'BLOCK','private reason',CURRENT_TIMESTAMP)").setParameter("a",action).setParameter("r",report).setParameter("u",b.id).executeUpdate();
  });
  try {
   deletion.request(confirm(b));
   assertThrows(IllegalStateException.class,()->QuarkusTransaction.requiringNew().run(()->{deletion.erase(b.id);throw new IllegalStateException("Simulated failure before commit");}));
   assertTrue(retention.jobs().contains(b.id));
   QuarkusTransaction.requiringNew().run(()->assertNotNull(User.findById(b.id)));
   deletion.erase(b.id);
   QuarkusTransaction.requiringNew().run(()-> {
    var em=User.getEntityManager();
    // A report about the deleted person is deleted; its audit entry stays minimized without the report link.
    assertEquals(0L,em.createNativeQuery("SELECT count(*) FROM {h-schema}reports WHERE id=:id",Long.class).setParameter("id",report).getSingleResult());
    var act=(Object[])em.createNativeQuery("SELECT reason,report_id,target_user_id FROM {h-schema}moderation_actions WHERE id=:id",Object[].class).setParameter("id",action).getSingleResult();
    assertEquals("[removed]",act[0]);assertNull(act[1]);assertNull(act[2]);
   });
   TestDataClock.value=Instant.now().plusSeconds(366L*86400);
   retention.clean();
   QuarkusTransaction.requiringNew().run(()->assertEquals(0L,User.getEntityManager().createNativeQuery("SELECT count(*) FROM {h-schema}moderation_actions WHERE id=:id",Long.class).setParameter("id",action).getSingleResult()));
  } finally { QuarkusTransaction.requiringNew().run(()-> {
   User.getEntityManager().createNativeQuery("DELETE FROM {h-schema}moderation_actions WHERE id=:id").setParameter("id",action).executeUpdate();
   User.getEntityManager().createNativeQuery("DELETE FROM {h-schema}reports WHERE id=:id").setParameter("id",report).executeUpdate();
  }); }
 }
 @Test void reporterDeletionKeepsLiveTargetButRemovesReporterData() {
  java.util.UUID report=java.util.UUID.randomUUID(),action=java.util.UUID.randomUUID();
  QuarkusTransaction.requiringNew().run(()-> {
   var em=User.getEntityManager();
   em.createNativeQuery("INSERT INTO {h-schema}reports(id,reporter_id,target_trip_id,target_url,category,description,good_faith,status,created_at,updated_at) VALUES (:r,:u,:t,:url,'OTHER','reporter text',true,'OPEN',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP)")
    .setParameter("r",report).setParameter("u",b.id).setParameter("t",trip).setParameter("url","/trips/"+trip).executeUpdate();
   em.createNativeQuery("INSERT INTO {h-schema}moderation_actions(id,report_id,target_trip_id,action,reason,created_at) VALUES (:a,:r,:t,'HIDE','reason quoting reporter',CURRENT_TIMESTAMP)").setParameter("a",action).setParameter("r",report).setParameter("t",trip).executeUpdate();
  });
  try {
   deletion.request(confirm(b));deletion.erase(b.id);
   QuarkusTransaction.requiringNew().run(()-> {
    var em=User.getEntityManager();
    var r=(Object[])em.createNativeQuery("SELECT reporter_id,reporter_name,reporter_email,description,target_trip_id,target_url FROM {h-schema}reports WHERE id=:id",Object[].class).setParameter("id",report).getSingleResult();
    assertNull(r[0]);assertNull(r[1]);assertNull(r[2]);assertEquals("[removed]",r[3]);
    assertEquals(trip,r[4]);assertEquals("/trips/"+trip,r[5]);
    var act=(Object[])em.createNativeQuery("SELECT reason,target_trip_id FROM {h-schema}moderation_actions WHERE id=:id",Object[].class).setParameter("id",action).getSingleResult();
    assertEquals("[removed]",act[0]);assertEquals(trip,act[1]);
   });
  } finally { QuarkusTransaction.requiringNew().run(()-> {
   User.getEntityManager().createNativeQuery("DELETE FROM {h-schema}moderation_actions WHERE id=:id").setParameter("id",action).executeUpdate();
   User.getEntityManager().createNativeQuery("DELETE FROM {h-schema}reports WHERE id=:id").setParameter("id",report).executeUpdate();
  }); }
 }
 @Test void lastActiveAdminCannotDeleteAccount() {
  @SuppressWarnings("unchecked")
  java.util.List<java.util.UUID> others=QuarkusTransaction.requiringNew().call(()->User.getEntityManager().createNativeQuery("SELECT id FROM {h-schema}users WHERE role='ADMIN'",java.util.UUID.class).getResultList());
  QuarkusTransaction.requiringNew().run(()->User.getEntityManager().createNativeQuery("UPDATE {h-schema}users SET role=CASE WHEN id=:a THEN 'ADMIN' ELSE 'USER' END WHERE id=:a OR role='ADMIN'").setParameter("a",a.id).executeUpdate());
  try {
   String token=confirm(a);
   AuthProblem refused=assertThrows(AuthProblem.class,()->deletion.request(token));
   assertEquals(409,refused.status);assertEquals("LAST_ADMIN",refused.code);
   QuarkusTransaction.requiringNew().run(()->assertEquals("ACTIVE",((User)User.findById(a.id)).status));
   QuarkusTransaction.requiringNew().run(()->User.getEntityManager().createNativeQuery("UPDATE {h-schema}users SET role='ADMIN' WHERE id=:c").setParameter("c",c.id).executeUpdate());
   deletion.request(token);
   QuarkusTransaction.requiringNew().run(()->assertEquals("DELETION_PENDING",((User)User.findById(a.id)).status));
  } finally { QuarkusTransaction.requiringNew().run(()-> {
   var em=User.getEntityManager();
   em.createNativeQuery("UPDATE {h-schema}users SET role='USER' WHERE id IN (:a,:c)").setParameter("a",a.id).setParameter("c",c.id).executeUpdate();
   if(!others.isEmpty())em.createNativeQuery("UPDATE {h-schema}users SET role='ADMIN' WHERE id IN (:ids)").setParameter("ids",others).executeUpdate();
  }); }
 }
 @Test void deletionRacesAcceptanceWithoutRestoringAccess() throws Exception {
  var application=apply(b);String token=confirm(b);
  try(var pool=java.util.concurrent.Executors.newFixedThreadPool(2)) {
   var latch=new java.util.concurrent.CountDownLatch(1);
   var removal=pool.submit(()->{latch.await();deletion.request(token);return true;});
   var decision=pool.submit(()->{latch.await();try{service.decide(a,application.id(),"accept");}catch(AuthProblem expected){}return true;});
   latch.countDown();removal.get(10,java.util.concurrent.TimeUnit.SECONDS);decision.get(10,java.util.concurrent.TimeUnit.SECONDS);
  }
  assertThrows(AuthProblem.class,()->service.contacts(a,trip,b.id));
  deletion.erase(b.id);
  QuarkusTransaction.requiringNew().run(()->assertEquals(0,TripApplication.count("applicantId",b.id)));
 }
 @Test void confirmationExpiresAndIsSessionBound() {
  String first=confirm(b);
  String second=QuarkusTransaction.requiringNew().call(()->sessions.create(User.findById(b.id)));
  assertThrows(AuthProblem.class,()->deletion.request(second));
  TestDataClock.value=Instant.now().plusSeconds(300);
  assertThrows(AuthProblem.class,()->deletion.request(first));
 }
 @Test void closureUsesWarsawDayAndRetentionBoundary() throws Exception {
  var cover=attachPhoto(false);
  apply(b);
  TestDataClock.value=Instant.parse("2027-01-04T22:59:59Z");
  retention.clean();
  QuarkusTransaction.requiringNew().run(()->assertEquals("OPEN",((Trip)Trip.findById(trip)).status));
  TestDataClock.value=Instant.parse("2027-01-04T23:00:00Z");
  retention.clean();
  assertEquals("REJECTED",service.mine(b).getFirst().status());
  TestDataClock.value=Instant.parse("2028-01-04T12:00:00Z");
  retention.clean();QuarkusTransaction.requiringNew().run(()->assertNotNull(Trip.findById(trip)));
  java.util.UUID tripReport=java.util.UUID.randomUUID();
  QuarkusTransaction.requiringNew().run(()->User.getEntityManager().createNativeQuery("INSERT INTO {h-schema}reports(id,reporter_id,target_trip_id,target_url,category,description,good_faith,status,created_at,updated_at) VALUES (:r,:u,:t,:url,'OTHER','about trip',true,'OPEN',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP)")
   .setParameter("r",tripReport).setParameter("u",c.id).setParameter("t",trip).setParameter("url","/trips/"+trip).executeUpdate());
  TestDataClock.value=Instant.parse("2028-01-05T12:00:00Z");
  retention.clean();QuarkusTransaction.requiringNew().run(()->assertNull(Trip.findById(trip)));
  QuarkusTransaction.requiringNew().run(()->assertEquals(0L,User.getEntityManager().createNativeQuery("SELECT count(*) FROM {h-schema}reports WHERE id=:id",Long.class).setParameter("id",tripReport).getSingleResult()));
  photoStore.clean();assertFalse(java.nio.file.Files.exists(cover));
 }
}
