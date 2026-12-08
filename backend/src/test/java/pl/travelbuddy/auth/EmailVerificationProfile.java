package pl.travelbuddy.auth;
/** Enables the stage 8A1 guard (disabled in the default test profile) and the controllable clock. */
public class EmailVerificationProfile implements io.quarkus.test.junit.QuarkusTestProfile {
 @Override public java.util.Map<String,String> getConfigOverrides(){return java.util.Map.of("auth.email-verification.required","true");}
 @Override public java.util.Set<Class<?>> getEnabledAlternatives(){return java.util.Set.of(pl.travelbuddy.TestDataClock.class);}
}
