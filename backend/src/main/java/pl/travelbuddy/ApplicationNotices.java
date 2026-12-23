package pl.travelbuddy;

import io.quarkus.mailer.Mail;
import io.quarkus.mailer.reactive.ReactiveMailer;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import pl.travelbuddy.auth.User;
import java.util.UUID;

/**
 * Stage B1: bell entry and e-mail for every step of an application.
 * The bell entry joins the caller's transaction; the e-mail leaves only after that transaction commits
 * and only when the entry was created, so rollbacks, repeats and inactive recipients send nothing.
 * Stage B2: a deleted trip takes its bell entries with it, so its pending applicants get the e-mail alone.
 */
@ApplicationScoped
public class ApplicationNotices {
 public enum Kind {
  RECEIVED("application_received", true,
   "nowe zgłoszenie na Twoją wyprawę", "Masz nowe zgłoszenie na wyprawę „%s”. Przeczytaj wiadomość i zdecyduj:",
   "new application to your trip", "You have a new application to your trip \"%s\". Read the message and decide:"),
  ACCEPTED("application_accepted", false,
   "Twoje zgłoszenie zostało przyjęte", "Organizator przyjął Twoje zgłoszenie na wyprawę „%s”. Kontakty grupy znajdziesz przy zgłoszeniu:",
   "your application was accepted", "The organizer accepted your application to the trip \"%s\". Find the group contacts next to your application:"),
  REJECTED("application_rejected", false,
   "Twoje zgłoszenie zostało odrzucone", "Organizator odrzucił Twoje zgłoszenie na wyprawę „%s”. Twoje zgłoszenia:",
   "your application was rejected", "The organizer rejected your application to the trip \"%s\". Your applications:"),
  // Also sent when the scheduler closes a past trip, so the text does not name who closed it.
  CLOSED("application_closed", false,
   "nabór na wyprawę został zamknięty", "Nabór na wyprawę „%s” został zamknięty przed rozpatrzeniem Twojego zgłoszenia. To nie jest ocena Twojej osoby. Twoje zgłoszenia:",
   "trip applications are closed", "Applications to the trip \"%s\" closed before yours was considered. This is not a judgement of you. Your applications:"),
  WITHDREW("participant_withdrew", true,
   "uczestnik zrezygnował z wyprawy", "Przyjęty uczestnik zrezygnował z wyprawy „%s”. Zobacz zgłoszenia:",
   "a participant left your trip", "An accepted participant left your trip \"%s\". See the applications:"),
  /** E-mail only: never stored as a bell entry. */
  TRIP_DELETED(null, false,
   "organizator usunął wyprawę", "Organizator usunął wyprawę „%s”, a razem z nią Twoje oczekujące zgłoszenie. To nie jest ocena Twojej osoby. Inne wyprawy:",
   "the organizer deleted the trip", "The organizer deleted the trip \"%s\" together with your pending application. This is not a judgement of you. Other trips:");

  final String code;
  final boolean organizer;
  private final String subjectPl, textPl, subjectEn, textEn;
  Kind(String code, boolean organizer, String subjectPl, String textPl, String subjectEn, String textEn) {
   this.code = code; this.organizer = organizer;
   this.subjectPl = subjectPl; this.textPl = textPl; this.subjectEn = subjectEn; this.textEn = textEn;
  }
 }
 public record Notice(String email, boolean english, Kind kind, UUID tripId, String tripTitle) {}

 @Inject NotificationService notifications;
 @Inject Event<Notice> committed;
 @Inject ReactiveMailer mailer;
 @ConfigProperty(name = "app.name") String appName;
 @ConfigProperty(name = "auth.frontend-url") String frontendUrl;

 @Transactional(Transactional.TxType.MANDATORY)
 public void record(Kind kind, Trip trip, UUID recipient, UUID application) {
  if (!notifications.notify(recipient, trip.id, application, kind.code)) return;
  User user = User.findById(recipient);
  committed.fire(new Notice(user.email, "en".equals(user.uiLocale), kind, trip.id, trip.title));
 }

 /** For a trip about to be deleted in the caller's transaction. Sent after commit, also only to active accounts. */
 @Transactional(Transactional.TxType.MANDATORY)
 public void tripDeleted(Trip trip, UUID applicant) {
  User user = User.findById(applicant);
  if ("ACTIVE".equals(user.status)) committed.fire(new Notice(user.email, "en".equals(user.uiLocale), Kind.TRIP_DELETED, trip.id, trip.title));
 }

 /** Does not wait for the mail server: the decision is already saved and must not depend on delivery. */
 void send(@Observes(during = TransactionPhase.AFTER_SUCCESS) Notice notice) {
  mailer.send(mail(notice)).subscribe().with(sent -> {},
   failure -> org.jboss.logging.Logger.getLogger(ApplicationNotices.class).warn("Application notification delivery failed"));
 }

 Mail mail(Notice notice) {
  Kind kind = notice.kind();
  boolean en = notice.english();
  String title = notice.tripTitle().replaceAll("\\s+", " ");
  String url = kind == Kind.TRIP_DELETED ? frontendUrl + (en ? "/en/trips" : "/pl/wyprawy")
   : frontendUrl + (en ? "/en" : "") + (kind.organizer ? "/my-trips/applications/" + notice.tripId() : "/my-applications");
  // The product name is configurable, so it stays in the nominative in front of the subject.
  return Mail.withText(notice.email(), appName + ": " + (en ? kind.subjectEn : kind.subjectPl),
   (en ? kind.textEn : kind.textPl).formatted(title) + "\n" + url);
 }
}
