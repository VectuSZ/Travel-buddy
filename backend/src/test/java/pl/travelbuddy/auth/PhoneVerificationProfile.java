package pl.travelbuddy.auth;
import java.util.*;
/** Phone verification is hidden by default (PLAN-BETA B0); its own tests turn the feature on. */
public class PhoneVerificationProfile extends EmailVerificationProfile {
 @Override public Map<String,String> getConfigOverrides(){
  var config=new HashMap<>(super.getConfigOverrides());
  config.put("app.features.phone-verification","true");
  return config;
 }
}
