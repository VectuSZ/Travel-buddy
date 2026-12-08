package pl.travelbuddy.auth;

import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

/** Stage 8A1: one-time e-mail verification links and the server-side guard for publishing, applying and messaging. */
@ApplicationScoped
public class EmailVerification {
 static final String PURPOSE = "EMAIL_VERIFY";
 @Inject Mailer mailer;
 @Inject DataClock clock;
 @ConfigProperty(name = "auth.frontend-url") String frontendUrl;
 @ConfigProperty(name = "app.name") String appName;
 @ConfigProperty(name = "auth.email-verification.required", defaultValue = "true") boolean required;
 @ConfigProperty(name = "auth.email-verification.ttl", defaultValue = "PT24H") Duration ttl;

 public boolean required() { return required; }

 /** Throws 403 EMAIL_NOT_VERIFIED when the guard is enabled and the account has no verified address. */
 public void require(User user) {
  if (required && user.emailVerifiedAt == null) throw new AuthProblem(403, "EMAIL_NOT_VERIFIED");
 }

 @Transactional public void request(User session) {
  User user = User.findById(session.id, LockModeType.PESSIMISTIC_WRITE);
  if (user == null || !"ACTIVE".equals(user.status)) throw new AuthProblem(401, "UNAUTHENTICATED");
  User.getEntityManager().refresh(user);
  if (user.emailVerifiedAt != null) throw new AuthProblem(409, "EMAIL_ALREADY_VERIFIED");
  Instant now = clock.now();
  AuthToken.update("consumedAt = ?1 where user = ?2 and purpose = ?3 and consumedAt is null", now, user, PURPOSE);
  String raw = Tokens.random();
  AuthToken t = new AuthToken(); t.id = UUID.randomUUID(); t.user = user; t.purpose = PURPOSE;
  t.tokenHash = Tokens.hash(raw); t.createdAt = now; t.expiresAt = now.plus(ttl); t.persistAndFlush();
  boolean en = "en".equals(user.uiLocale);
  // Fragment keeps the token out of HTTP request lines, access logs and Referer headers.
  String url = frontendUrl + (en ? "/en" : "") + "/verify-email#token=" + raw;
  try {
   mailer.send(Mail.withText(user.email, en ? "Confirm your " + appName + " email address" : "Potwierdź adres e-mail w " + appName,
    (en ? "Open this link within 24 hours to confirm your email address. If you did not create an account, ignore this message.\n"
        : "Otwórz ten link w ciągu 24 godzin, aby potwierdzić adres e-mail. Jeśli nie zakładasz konta, zignoruj tę wiadomość.\n") + url));
  } catch (RuntimeException e) {
   org.jboss.logging.Logger.getLogger(EmailVerification.class).warn("Email verification delivery failed");
   throw new AuthProblem(503, "MAIL_UNAVAILABLE");
  }
 }

 @Transactional public void confirm(String token) {
  if (!Tokens.valid(token)) throw new AuthProblem(400, "TOKEN_INVALID");
  AuthToken t = AuthToken.find("tokenHash = ?1 and purpose = ?2", Tokens.hash(token), PURPOSE).firstResult();
  if (t == null) throw new AuthProblem(400, "TOKEN_INVALID");
  // Same lock order as password reset: user first, then token.
  User u = t.user;
  User.getEntityManager().refresh(u, LockModeType.PESSIMISTIC_WRITE);
  AuthToken.getEntityManager().refresh(t, LockModeType.PESSIMISTIC_WRITE);
  Instant now = clock.now();
  if (t.consumedAt != null || !t.expiresAt.isAfter(now) || !"ACTIVE".equals(u.status)) throw new AuthProblem(400, "TOKEN_INVALID");
  if (u.emailVerifiedAt == null) u.emailVerifiedAt = now;
  u.updatedAt = now;
  AuthToken.update("consumedAt = ?1 where user = ?2 and purpose = ?3 and consumedAt is null", now, u, PURPOSE);
 }
}
