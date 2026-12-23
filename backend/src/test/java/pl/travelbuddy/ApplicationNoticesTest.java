package pl.travelbuddy;

import io.quarkus.mailer.*;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.LockModeType;
import org.junit.jupiter.api.*;
import pl.travelbuddy.auth.*;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

/** Stage B1: one bell entry and one e-mail per application step, only for the right recipient and only after commit. */
@QuarkusTest
class ApplicationNoticesTest extends ApplicationFixture {
 static final String RECEIVED = "application_received", ACCEPTED = "application_accepted", REJECTED = "application_rejected",
  CLOSED = "application_closed", WITHDREW = "participant_withdrew";
 @Inject MockMailbox mailbox;
 @Inject NotificationService notifications;
 @Inject DataRetention retention;

 @BeforeEach void clearMailbox() { mailbox.clear(); }

 /** Asserts the bell of one account and that it received exactly one e-mail per entry. */
 void expect(User u, String... kinds) throws InterruptedException {
  List<?> bell = QuarkusTransaction.requiringNew().call(() -> Trip.getEntityManager()
   .createNativeQuery("SELECT kind FROM {h-schema}notifications WHERE recipient=:u ORDER BY id").setParameter("u", u.id).getResultList());
  assertEquals(List.of(kinds), bell);
  long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
  while (mails(u).size() < kinds.length && System.nanoTime() < deadline) Thread.sleep(20);
  assertEquals(kinds.length, mails(u).size());
 }
 List<Mail> mails(User u) { return mailbox.getMailsSentTo(u.email); }
 void run(Runnable change) { QuarkusTransaction.requiringNew().run(change); }
 void close() { trips.transition(a, trip, json.createObjectNode().put("version", trips.mine(a, trip).version()), false); }

 @Test void everyStepNotifiesOnlyTheOtherSide() throws Exception {
  var first = apply(b);
  expect(a, RECEIVED); expect(b);
  service.decide(a, first.id(), "accept");
  expect(a, RECEIVED); expect(b, ACCEPTED);
  service.decide(b, first.id(), "withdraw");
  expect(a, RECEIVED, WITHDREW); expect(b, ACCEPTED);
  var second = apply(c);
  service.decide(a, second.id(), "reject");
  assertThrows(AuthProblem.class, () -> service.decide(a, second.id(), "reject"));
  expect(a, RECEIVED, WITHDREW, RECEIVED); expect(b, ACCEPTED); expect(c, REJECTED); expect(d);
 }

 @Test void withdrawingPendingApplicationIsSilent() throws Exception {
  service.decide(b, apply(b).id(), "withdraw");
  expect(a, RECEIVED); expect(b);
 }

 @Test void closingNotifiesEveryPendingApplicant() throws Exception {
  var accepted = apply(b); service.decide(a, accepted.id(), "accept");
  run(() -> Trip.update("targetPeople=5 where id=?1", trip));
  apply(c); apply(d);
  close();
  expect(b, ACCEPTED); expect(c, CLOSED); expect(d, CLOSED); expect(a, RECEIVED, RECEIVED, RECEIVED);
  assertEquals("REJECTED", service.mine(c).getFirst().status());
  assertEquals("Travel Buddy: nabór na wyprawę został zamknięty", mails(c).getFirst().getSubject());
 }

 @Test void schedulerClosingPastTripNotifiesPendingApplicants() throws Exception {
  apply(b);
  run(() -> Trip.update("dateFrom=?1, dateTo=?2 where id=?3", LocalDate.now().minusDays(5), LocalDate.now().minusDays(3), trip));
  retention.clean(); retention.clean();
  assertEquals("CLOSED", trips.mine(a, trip).status());
  expect(b, CLOSED); expect(a, RECEIVED);
 }

 @Test void rolledBackChangeSendsNothing() throws Exception {
  assertThrows(IllegalStateException.class, () -> run(() -> { apply(b); throw new IllegalStateException("rollback"); }));
  Thread.sleep(200);
  expect(a); assertEquals(0, mailbox.getTotalMessagesSent());
 }

 @Test void inactiveRecipientGetsNothing() throws Exception {
  var application = apply(b); service.decide(a, application.id(), "accept");
  var pending = apply(c);
  run(() -> User.update("status='BLOCKED' where id in ?1", List.of(a.id, c.id)));
  mailbox.clear();
  service.decide(b, application.id(), "withdraw");
  run(() -> trips.close(Trip.findById(trip), java.time.Instant.now()));
  Thread.sleep(200);
  assertEquals(0, mailbox.getTotalMessagesSent());
  assertEquals("REJECTED", QuarkusTransaction.requiringNew().call(() -> TripApplication.<TripApplication>findById(pending.id()).status));
 }

 @Test void mailsUseRecipientLanguageAndLinkWithoutPrivateData() throws Exception {
  run(() -> User.update("uiLocale='en' where id=?1", b.id));
  run(() -> Trip.update("title=?1 where id=?2", "Tatry\n100%s", trip));
  var application = apply(b); service.decide(a, application.id(), "accept");
  expect(a, RECEIVED); expect(b, ACCEPTED);
  Mail toOrganizer = mails(a).getFirst(), toApplicant = mails(b).getFirst();
  assertEquals("Travel Buddy: nowe zgłoszenie na Twoją wyprawę", toOrganizer.getSubject());
  assertEquals("Masz nowe zgłoszenie na wyprawę „Tatry 100%s”. Przeczytaj wiadomość i zdecyduj:\nhttp://localhost:3000/my-trips/applications/" + trip, toOrganizer.getText());
  assertEquals("Travel Buddy: your application was accepted", toApplicant.getSubject());
  assertTrue(toApplicant.getText().endsWith("\nhttp://localhost:3000/en/my-applications"));
  for (Mail mail : List.of(toOrganizer, toApplicant))
   for (String secret : List.of("Private application message", "private-", a.email, b.email, "Traveler")) assertFalse(mail.getText().contains(secret));
 }

 /** The entry references the recipient's row; if that waited for a row lock, applying while the organizer edits would deadlock. */
 @Test void recipientRowLockDoesNotBlockNotifications() throws Exception {
  try (var pool = Executors.newSingleThreadExecutor()) {
   run(() -> {
    User locked = User.findById(a.id, LockModeType.PESSIMISTIC_WRITE);
    User.getEntityManager().refresh(locked, LockModeType.PESSIMISTIC_WRITE);
    var other = pool.submit(() -> QuarkusTransaction.requiringNew().call(() -> notifications.notify(a.id, trip, UUID.randomUUID(), RECEIVED)));
    try { assertTrue(other.get(5, TimeUnit.SECONDS)); }
    catch (TimeoutException e) { fail("notification waits for the locked recipient"); }
    catch (InterruptedException | ExecutionException e) { throw new IllegalStateException(e); }
   });
  }
 }
}
