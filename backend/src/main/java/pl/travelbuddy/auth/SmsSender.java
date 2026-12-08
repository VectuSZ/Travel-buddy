package pl.travelbuddy.auth;

import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Stage 8A2 SMS adapter. Locally ("mailpit") messages go to Mailpit as sms+<last two digits>@sms.local;
 * the real provider is chosen in stage 9. With "none" (production default) sending is refused.
 */
@ApplicationScoped
public class SmsSender {
 @Inject Mailer mailer;
 @ConfigProperty(name = "auth.phone.sms-sink", defaultValue = "none") String sink;

 public boolean available() { return "mailpit".equals(sink); }

 public void send(String last2, String text) {
  if (!available()) throw new AuthProblem(503, "SMS_UNAVAILABLE");
  mailer.send(Mail.withText("sms+" + last2 + "@sms.local", "SMS", text));
 }
}
