package pl.travelbuddy.auth;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import pl.travelbuddy.shared.Features;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

/** Stage 8A2: optional phone confirmation (D1). Never blocks any action; adds a public PHONE label. */
@ApplicationScoped
public class PhoneVerifications {
 public enum Result { VERIFIED, WRONG_CODE, TOO_MANY_ATTEMPTS, INVALID }
 static final int MAX_ATTEMPTS = 5;
 private static final SecureRandom RANDOM = new SecureRandom();
 @Inject DataClock clock;
 @Inject SmsSender sms;
 @Inject RateLimiter limiter;
 @ConfigProperty(name = "app.name") String appName;
 @ConfigProperty(name = "auth.phone.hmac-secret", defaultValue = "") String secret;
 @ConfigProperty(name = "auth.phone.code-ttl", defaultValue = "PT10M") Duration ttl;

 static String normalize(String phone) {
  if (phone == null) throw new AuthProblem(400, "INVALID_PHONE");
  String p = phone.replaceAll("[\\s()-]", "");
  if (!p.matches("\\+[1-9][0-9]{7,14}")) throw new AuthProblem(400, "INVALID_PHONE");
  return p;
 }
 byte[] hmac(String value) {
  if (secret.length() < 16) throw new AuthProblem(503, "SMS_UNAVAILABLE");
  try {
   Mac mac = Mac.getInstance("HmacSHA256");
   mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
   return mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
  } catch (java.security.GeneralSecurityException e) { throw new IllegalStateException(e); }
 }
 static byte[] codeHash(UUID user, String code) { return Tokens.hash(user + ":" + code); }

 @Transactional public void request(User session, String phone) {
  String number = normalize(phone);
  if (!sms.available()) throw new AuthProblem(503, "SMS_UNAVAILABLE");
  byte[] numberHmac = hmac(number);
  String numberKey = java.util.HexFormat.of().formatHex(numberHmac);
  limiter.check("phone-account-hour:" + session.id, 3, Duration.ofHours(1));
  limiter.check("phone-account-day:" + session.id, 5, Duration.ofDays(1));
  limiter.check("phone-number-hour:" + numberKey, 3, Duration.ofHours(1));
  User user = User.findById(session.id, LockModeType.PESSIMISTIC_WRITE);
  if (user == null || !"ACTIVE".equals(user.status)) throw new AuthProblem(401, "UNAUTHENTICATED");
  if (PhoneVerification.count("verifiedHmac = ?1 and userId <> ?2", numberHmac, user.id) > 0) throw new AuthProblem(409, "PHONE_UNAVAILABLE");
  Instant now = clock.now();
  PhoneVerification v = PhoneVerification.findById(user.id);
  if (v == null) { v = new PhoneVerification(); v.userId = user.id; v.updatedAt = now; v.persist(); }
  String code = String.format("%06d", RANDOM.nextInt(1_000_000));
  v.pendingHmac = numberHmac; v.pendingLast2 = number.substring(number.length() - 2);
  v.codeHash = codeHash(user.id, code); v.attempts = 0; v.expiresAt = now.plus(ttl); v.updatedAt = now;
  boolean en = "en".equals(user.uiLocale);
  try {
   sms.send(v.pendingLast2, (en ? "Your " + appName + " code: " : "Kod " + appName + ": ") + code + (en ? ". Valid for 10 minutes." : ". Ważny 10 minut."));
  } catch (AuthProblem e) { throw e; }
  catch (RuntimeException e) {
   org.jboss.logging.Logger.getLogger(PhoneVerifications.class).warn("Phone verification delivery failed");
   throw new AuthProblem(503, "SMS_UNAVAILABLE");
  }
 }

 /** Returns a result instead of throwing so a wrong attempt is committed together with its counter. */
 @Transactional public Result confirm(User session, String code) {
  if (code == null || !code.matches("[0-9]{6}")) return Result.INVALID;
  User.findById(session.id, LockModeType.PESSIMISTIC_WRITE);
  PhoneVerification v = PhoneVerification.findById(session.id, LockModeType.PESSIMISTIC_WRITE);
  Instant now = clock.now();
  if (v == null || v.codeHash == null || !v.expiresAt.isAfter(now)) return Result.INVALID;
  if (v.attempts >= MAX_ATTEMPTS) return Result.TOO_MANY_ATTEMPTS;
  if (!MessageDigest.isEqual(v.codeHash, codeHash(session.id, code))) {
   v.attempts++; v.updatedAt = now;
   return v.attempts >= MAX_ATTEMPTS ? Result.TOO_MANY_ATTEMPTS : Result.WRONG_CODE;
  }
  if (PhoneVerification.count("verifiedHmac = ?1 and userId <> ?2", v.pendingHmac, session.id) > 0) throw new AuthProblem(409, "PHONE_UNAVAILABLE");
  v.verifiedHmac = v.pendingHmac; v.verifiedLast2 = v.pendingLast2; v.verifiedAt = now;
  v.pendingHmac = null; v.pendingLast2 = null; v.codeHash = null; v.expiresAt = null; v.attempts = 0; v.updatedAt = now;
  try { PhoneVerification.flush(); }
  catch (org.hibernate.exception.ConstraintViolationException e) { throw new AuthProblem(409, "PHONE_UNAVAILABLE"); }
  return Result.VERIFIED;
 }

 @Transactional public void remove(User session) { PhoneVerification.deleteById(session.id); }

 /** Last two digits of the confirmed number, or null; never the full number. Hidden together with the feature. */
 public static String verifiedLast2(UUID user) {
  if (!Features.enabled(Features.PHONE_VERIFICATION)) return null;
  PhoneVerification v = PhoneVerification.findById(user);
  return v == null || v.verifiedAt == null ? null : v.verifiedLast2;
 }
}
