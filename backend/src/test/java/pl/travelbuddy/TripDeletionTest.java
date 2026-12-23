package pl.travelbuddy;

import com.fasterxml.jackson.databind.node.ObjectNode;
import io.quarkus.mailer.*;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.*;
import jakarta.inject.Inject;
import org.junit.jupiter.api.*;
import pl.travelbuddy.auth.*;
import pl.travelbuddy.moderation.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

/** Stage B2: the organizer deletes a trip nobody was accepted to; moderation evidence and the publication limit survive. */
@QuarkusTest
@TestProfile(AccountDeletionTest.Isolated.class)
class TripDeletionTest extends ApplicationFixture {
 @Inject MockMailbox mailbox;
 @Inject ModerationService moderation;
 @Inject ReportChallenge challenge;
 @Inject AccountDeletion accounts;
 @Inject DataRetention retention;
 @Inject Passwords passwords;

 @BeforeEach void prepare() {
  TestDataClock.value = null; mailbox.clear();
  run(() -> User.update("role='ADMIN' where id=?1", d.id));
 }
 @AfterEach void removeRecords() {
  TestDataClock.value = null;
  run(() -> {
   var users = List.of(a.id, b.id, c.id, d.id);
   ModerationAction.delete("adminId in ?1 or targetTripId = ?2 or removedTripId = ?2", users, trip);
   Report.delete("reporterId in ?1 or targetTripId = ?2 or removedTripId = ?2", users, trip);
   TripApplication.delete("tripId in (select t.id from Trip t where t.organizerId in ?1)", users);
   Trip.delete("organizerId in ?1", users);
  });
 }

 void run(Runnable change) { QuarkusTransaction.requiringNew().run(change); }
 <T> T read(Callable<T> query) { return QuarkusTransaction.requiringNew().call(query); }
 long rows(String table, String column) {
  return read(() -> (Long) Trip.getEntityManager().createNativeQuery("SELECT count(*) FROM {h-schema}" + table + " WHERE " + column + "=:t", Long.class).setParameter("t", trip).getSingleResult());
 }
 boolean exists() { return read(() -> Trip.findById(trip) != null); }
 List<Mail> mails(User u, int expected) throws InterruptedException {
  long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
  while (mailbox.getMailsSentTo(u.email).size() < expected && System.nanoTime() < deadline) Thread.sleep(20);
  assertEquals(expected, mailbox.getMailsSentTo(u.email).size());
  return mailbox.getMailsSentTo(u.email);
 }
 void refused(int status, String code, org.junit.jupiter.api.function.Executable call) {
  var e = assertThrows(AuthProblem.class, call); assertEquals(status, e.status); assertEquals(code, e.code);
 }
 UUID report() {
  return moderation.report(c, json.createObjectNode().put("targetTripId", trip.toString()).put("targetUrl", "/trips/" + trip)
   .put("category", "SPAM").put("description", "Trip review").put("goodFaith", true).put("token", challenge.issue()));
 }
 ObjectNode reason() { return json.createObjectNode().put("reason", "Reviewed"); }
 UUID draft() { return trips.create(a, json.createObjectNode().put("title", "Draft")).id(); }

 @Test void onlyTheOrganizerAndOnlyWithoutParticipants() {
  refused(404, "TRIP_NOT_FOUND", () -> trips.delete(b, trip));
  refused(404, "TRIP_NOT_FOUND", () -> trips.delete(a, UUID.randomUUID()));
  var application = apply(b); service.decide(a, application.id(), "accept");
  assertTrue(trips.mine(a).getFirst().hasParticipants());
  refused(409, "TRIP_HAS_PARTICIPANTS", () -> trips.delete(a, trip));
  run(() -> trips.close(Trip.findById(trip), Instant.now()));
  refused(409, "TRIP_HAS_PARTICIPANTS", () -> trips.delete(a, trip));
  assertTrue(exists());
  service.decide(b, application.id(), "withdraw");
  assertFalse(trips.mine(a).getFirst().hasParticipants());
  trips.delete(a, trip);
  assertFalse(exists());
  refused(404, "TRIP_NOT_FOUND", () -> trips.delete(a, trip));
 }

 @Test void draftDisappearsWithoutTrace() {
  UUID draft = draft();
  trips.delete(a, draft);
  assertNull(read(() -> Trip.findById(draft)));
  assertNull(read(() -> RemovedTrip.findById(draft)));
  assertTrue(exists());
 }

 @Test void pendingApplicantsGetOneMailAndNothingIsLeft() throws Exception {
  run(() -> { User.update("uiLocale='en' where id=?1", c.id); Trip.update("targetPeople=9, title=?1 where id=?2", "Tatry\n100%s", trip); });
  service.decide(b, apply(b).id(), "withdraw"); apply(b);
  apply(c);
  service.decide(a, apply(d).id(), "reject");
  mails(a, 4); mails(d, 1); mailbox.clear();
  trips.delete(a, trip);
  var polish = mails(b, 1).getFirst(); var english = mails(c, 1).getFirst();
  assertEquals("Travel Buddy: organizator usunął wyprawę", polish.getSubject());
  assertEquals("Organizator usunął wyprawę „Tatry 100%s”, a razem z nią Twoje oczekujące zgłoszenie. To nie jest ocena Twojej osoby. Inne wyprawy:\nhttp://localhost:3000/pl/wyprawy", polish.getText());
  assertEquals("Travel Buddy: the organizer deleted the trip", english.getSubject());
  assertTrue(english.getText().endsWith("\nhttp://localhost:3000/en/trips"));
  mails(a, 0); mails(d, 0);
  for (String table : List.of("applications", "trip_locations", "notifications", "trip_proposals", "trip_vote_history")) assertEquals(0, rows(table, "trip_id"), table);
  assertTrue(service.mine(b).isEmpty());
 }

 @Test void rollbackAndInactiveApplicantSendNothing() throws Exception {
  apply(b); apply(c); mails(a, 2); mailbox.clear();
  assertThrows(IllegalStateException.class, () -> run(() -> { trips.delete(a, trip); throw new IllegalStateException("rollback"); }));
  assertTrue(exists());
  run(() -> User.update("status='BLOCKED' where id=?1", b.id));
  trips.delete(a, trip);
  mails(c, 1); Thread.sleep(200);
  assertEquals(1, mailbox.getTotalMessagesSent());
 }

 @Test void reportAndAuditStillShowWhatAndWhose() {
  UUID open = report();
  moderation.act(d, trip, "hide", reason());
  trips.delete(a, trip);
  for (String type : List.of("TRIP", "ALL")) {
   var view = moderation.list(d, type, "OPEN", "ALL").stream().filter(v -> v.id().equals(open)).findFirst().orElseThrow();
   assertEquals("Test", view.targetLabel()); assertEquals("Plan\n\nTravelers", view.targetContent());
   assertEquals("REMOVED", view.targetStatus()); assertNull(view.targetTripId());
   assertEquals(new ModerationService.Organizer(a.id, "Traveler"), view.removedTripOrganizer());
   assertEquals("Trip review", view.description());
  }
  assertTrue(moderation.list(d, "USER", "OPEN", "ALL").stream().noneMatch(v -> v.id().equals(open)));
  assertEquals("RESOLVED", moderation.resolve(d, open, reason().put("status", "RESOLVED")).status());
  List<ModerationAction> audit = read(() -> ModerationAction.list("removedTripId", trip));
  assertEquals(Set.of("HIDE", "RESOLVED"), new HashSet<>(audit.stream().map(x -> x.action).toList()));
  assertTrue(audit.stream().allMatch(x -> "Reviewed".equals(x.reason) && d.id.equals(x.adminId)));

  // The trace lives exactly as long as the records that need it.
  TestDataClock.value = Instant.now().plus(Duration.ofDays(300)); retention.clean();
  assertNotNull(read(() -> RemovedTrip.findById(trip)));
  TestDataClock.value = Instant.now().plus(Duration.ofDays(370)); retention.clean();
  assertNull(read(() -> RemovedTrip.findById(trip))); assertNull(read(() -> Report.findById(open)));
 }

 @Test void deletingTheAccountLaterErasesTheTraceAndItsReports() {
  UUID open = report();
  moderation.act(d, trip, "hide", reason());
  trips.delete(a, trip);
  String token = read(() -> { User u = User.findById(a.id); u.passwordHash = passwords.hash("deletion-test-password"); User.getEntityManager().flush(); return sessions.create(u); });
  accounts.confirmPassword(token, "deletion-test-password"); accounts.request(token);
  UUID hide = read(() -> ModerationAction.<ModerationAction>find("removedTripId", trip).firstResult().id);
  accounts.erase(a.id);
  assertNull(read(() -> User.findById(a.id))); assertNull(read(() -> RemovedTrip.findById(trip))); assertNull(read(() -> Report.findById(open)));
  ModerationAction audit = read(() -> ModerationAction.findById(hide));
  assertEquals("[removed]", audit.reason); assertNull(audit.removedTripId); assertNull(audit.targetTripId);
  run(() -> ModerationAction.deleteById(hide));
 }

 @Test void deletingDoesNotGiveAPublicationBack() {
  List<UUID> published = new ArrayList<>(List.of(trip));
  while (published.size() < 3) published.add(publish(copy()));
  UUID extra = copy();
  refused(429, "TRIP_PUBLICATION_LIMIT", () -> publish(extra));
  trips.delete(a, published.get(2));
  refused(429, "TRIP_PUBLICATION_LIMIT", () -> publish(extra));
  UUID unpublished = published.get(1);
  trips.unpublish(a, unpublished, version(unpublished)); trips.delete(a, unpublished);
  refused(429, "TRIP_PUBLICATION_LIMIT", () -> publish(extra));
  RemovedTrip trace = read(() -> RemovedTrip.findById(unpublished));
  assertNull(trace.title); assertNull(trace.content);
  retention.clean();
  assertEquals(2, read(() -> RemovedTrip.count("organizerId", a.id)));
  TestDataClock.value = LocalDate.now(ZoneOffset.UTC).plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC); retention.clean();
  assertEquals(0, read(() -> RemovedTrip.count("organizerId", a.id)));
 }
 ObjectNode version(UUID id) { return json.createObjectNode().put("version", trips.mine(a, id).version()); }
 UUID publish(UUID id) { trips.transition(a, id, version(id), true); return id; }
 UUID copy() {
  ObjectNode n = json.createObjectNode().put("title", "Next").put("itinerary", "Plan").put("lookingFor", "People").put("contentLanguage", "pl").put("dateMode", "EXACT")
   .put("dateFrom", "2027-08-01").put("dateTo", "2027-08-03").put("targetPeople", 3).put("budgetMin", 1).put("budgetMax", 10);
  n.putArray("styles").add("trekking"); n.putArray("locations").addObject().put("countryCode", "PL");
  return trips.create(a, n).id();
 }

 @Test void acceptanceAndDeletionNeverBothSucceed() throws Exception {
  int deleted = 0, rounds = 12;
  try (var pool = Executors.newFixedThreadPool(2)) {
   for (int i = 0; i < rounds; i++) {
    if (!exists()) setupTripAgain();
    UUID application = apply(b).id();
    mails(a, 1); mailbox.clear();
    var start = new CyclicBarrier(2); int head = i % 2, round = i;
    Future<String> removal = pool.submit(() -> attempt(start, head * 6L * round, () -> trips.delete(a, trip)));
    Future<String> decision = pool.submit(() -> attempt(start, 0, () -> service.decide(a, application, "accept")));
    String removed = removal.get(10, TimeUnit.SECONDS), accepted = decision.get(10, TimeUnit.SECONDS);
    if (removed.equals("OK")) {
     deleted++;
     assertTrue(Set.of("TRIP_NOT_FOUND", "APPLICATION_NOT_FOUND").contains(accepted), accepted);
     assertFalse(exists());
     assertEquals("Travel Buddy: organizator usunął wyprawę", mails(b, 1).getFirst().getSubject());
    } else {
     assertEquals("TRIP_HAS_PARTICIPANTS", removed); assertEquals("OK", accepted);
     assertTrue(exists());
     assertEquals("Travel Buddy: Twoje zgłoszenie zostało przyjęte", mails(b, 1).getFirst().getSubject());
     service.decide(b, application, "withdraw");
     run(() -> TripApplication.deleteById(application));
     mails(a, 1);
    }
    mailbox.clear();
   }
  }
  System.out.println("Deletion won " + deleted + " of " + rounds + " races");
 }
 /** Both orders forced: the second operation waits for the first to commit and is then refused. */
 @Test void theFirstOfAcceptanceAndDeletionWins() throws Exception {
  try (var pool = Executors.newSingleThreadExecutor()) {
   UUID application = apply(b).id();
   assertEquals("TRIP_HAS_PARTICIPANTS", second(pool, () -> service.decide(a, application, "accept"), () -> trips.delete(a, trip)));
   assertTrue(exists());
   service.decide(b, application, "withdraw");
   UUID pending = apply(c).id();
   assertEquals("TRIP_NOT_FOUND", second(pool, () -> trips.delete(a, trip), () -> service.decide(a, pending, "accept")));
   assertFalse(exists());
  }
 }
 String second(ExecutorService pool, Runnable first, Runnable next) throws Exception {
  Future<?>[] waiting = new Future<?>[1];
  run(() -> {
   first.run(); Trip.flush();
   waiting[0] = pool.submit(next);
   try { Thread.sleep(300); } catch (InterruptedException e) { throw new IllegalStateException(e); }
   assertFalse(waiting[0].isDone(), "the second operation waits");
  });
  return ((AuthProblem) assertThrows(ExecutionException.class, () -> waiting[0].get(10, TimeUnit.SECONDS)).getCause()).code;
 }
 String attempt(CyclicBarrier start, long delay, Runnable change) throws Exception {
  start.await(5, TimeUnit.SECONDS); Thread.sleep(delay);
  try { change.run(); return "OK"; } catch (AuthProblem e) { return e.code; }
 }
 void setupTripAgain() {
  UUID id = copy();
  run(() -> { Trip.update("status='OPEN', publishedAt=?1 where id=?2", Instant.now(), id); });
  trip = id;
 }

 /** Whichever goes first, a report never ends up without its trip or a trace of it. */
 @Test void reportFiledDuringDeletionIsRefusedOrKept() throws Exception {
  try (var pool = Executors.newSingleThreadExecutor()) {
   var filed = new CountDownLatch(1);
   Future<?>[] deletion = new Future<?>[1];
   UUID kept = read(() -> {
    UUID id = report(); Report.flush();
    deletion[0] = pool.submit(() -> { filed.countDown(); trips.delete(a, trip); });
    filed.await(); Thread.sleep(300); assertFalse(deletion[0].isDone(), "deletion waits for the report");
    return id;
   });
   deletion[0].get(10, TimeUnit.SECONDS);
   assertEquals(trip, read(() -> Report.<Report>findById(kept).removedTripId));

   setupTripAgain();
   Future<?>[] late = new Future<?>[1];
   run(() -> {
    trips.delete(a, trip);
    late[0] = pool.submit(this::report);
    try { Thread.sleep(300); } catch (InterruptedException e) { throw new IllegalStateException(e); }
    assertFalse(late[0].isDone(), "the report waits for the deletion");
   });
   var e = assertThrows(ExecutionException.class, () -> late[0].get(10, TimeUnit.SECONDS));
   assertEquals("TARGET_NOT_FOUND", ((AuthProblem) e.getCause()).code);
  }
 }

 @Test void endpointIsProtectedAndDoesNotRevealReports() {
  report();
  var csrf = given().get("/api/v1/auth/csrf");
  String owner = read(() -> sessions.create(User.findById(a.id))), stranger = read(() -> sessions.create(User.findById(b.id)));
  String url = "/api/v1/trips/" + trip;
  given().cookie("session", owner).delete(url).then().statusCode(403);
  given().cookies(csrf.cookies()).header("Origin", "http://localhost:3000").header("X-CSRF-TOKEN", csrf.<String>path("token")).delete(url).then().statusCode(401);
  given().cookies(csrf.cookies()).cookie("session", stranger).header("Origin", "http://localhost:3000").header("X-CSRF-TOKEN", csrf.<String>path("token")).delete(url).then().statusCode(404);
  assertTrue(exists());
  given().cookies(csrf.cookies()).cookie("session", owner).header("Origin", "http://localhost:3000").header("X-CSRF-TOKEN", csrf.<String>path("token")).delete(url)
   .then().statusCode(204).header("Cache-Control", "private, no-store").body(is(emptyString()));
  given().get(url).then().statusCode(404);
  given().cookie("session", owner).get("/api/v1/me/trips").then().statusCode(200).body("size()", is(0));
 }
}
