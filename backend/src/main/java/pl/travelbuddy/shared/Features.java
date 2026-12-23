package pl.travelbuddy.shared;

import org.eclipse.microprofile.config.ConfigProvider;
import pl.travelbuddy.auth.AuthProblem;

/** Runtime switches for finished code that is not part of the current release (docs/PLAN-BETA.md). Off unless configured. */
public final class Features {
 private Features() {}
 public static final String PHONE_VERIFICATION = "app.features.phone-verification";

 public static boolean enabled(String key) { return ConfigProvider.getConfig().getOptionalValue(key, Boolean.class).orElse(false); }

 /** A disabled feature behaves like a missing endpoint. */
 public static void require(String key) { if (!enabled(key)) throw new AuthProblem(404, "NOT_FOUND"); }
}
