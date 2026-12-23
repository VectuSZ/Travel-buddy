package pl.travelbuddy.auth;
import io.quarkus.mailer.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;
import org.eclipse.microprofile.config.inject.ConfigProperty;
@ApplicationScoped
public class ResetMailer {
 @Inject Mailer mailer;
 @ConfigProperty(name="auth.frontend-url") String frontendUrl;
 @Inject io.quarkus.mailer.reactive.ReactiveMailer background;
 @ConfigProperty(name="app.name") String appName;
 public record PasswordChanged(String email, boolean english) {}
 /** Stage B2: information only, without any link. Leaves after commit and does not hold up the answer. */
 void changed(@Observes(during=TransactionPhase.AFTER_SUCCESS) PasswordChanged event) {
  boolean en=event.english();
  background.send(Mail.withText(event.email(),appName+(en?": your password was changed":": hasło zostało zmienione"),
   en?"The password to your account was changed and all other devices were signed out. If it was not you, choose “Forgot password” on the sign-in page right away."
     :"Hasło do Twojego konta zostało zmienione, a pozostałe urządzenia wylogowane. Jeśli to nie Ty, od razu wybierz „Nie pamiętam hasła” na stronie logowania."))
   .subscribe().with(sent -> {},failure -> org.jboss.logging.Logger.getLogger(ResetMailer.class).warn("Password change notice delivery failed"));
 }
 public void send(User user, String token) {
  boolean en="en".equals(user.uiLocale);
  // Fragment is not sent in HTTP URLs, access logs or Referer headers.
  String url=frontendUrl+(en?"/en":"")+"/reset-password#token="+token;
  mailer.send(Mail.withText(user.email,en?"Reset your password":"Zresetuj hasło",
   (en?"Use this link within 30 minutes. If you did not request this, ignore this message.\n":"Użyj linku w ciągu 30 minut. Jeśli nie prosisz o reset, zignoruj tę wiadomość.\n")+url));
 }
}
