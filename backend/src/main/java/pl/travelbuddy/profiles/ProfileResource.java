package pl.travelbuddy.profiles;
import pl.travelbuddy.auth.*;
import pl.travelbuddy.shared.Features;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import io.vertx.ext.web.RoutingContext;
import java.util.UUID;
@Path("/api/v1") @Produces("application/json")
public class ProfileResource {
 @Inject SessionService sessions;
 @Inject ProfileService profiles;
 @Inject AccountDeletion deletion;
 @DELETE @Path("/me") public jakarta.ws.rs.core.Response delete() {
  var cookie=routing.request().getCookie(sessions.cookieName());
  deletion.request(cookie==null?null:cookie.getValue());
  return jakarta.ws.rs.core.Response.accepted().cookie(sessions.cookie("")).build();
 }
 @Inject RoutingContext routing;
 User user() { var c=routing.request().getCookie(sessions.cookieName()); return sessions.require(c==null?null:c.getValue()); }
 @Inject EmailVerification verification;
 @Inject RateLimiter limiter;
 @POST @Path("/me/email-verification") public jakarta.ws.rs.core.Response requestVerification() {
  User u=user();
  verification.request(u); return jakarta.ws.rs.core.Response.accepted(verification.status(u)).build();
 }
 @GET @Path("/me/email-verification") public EmailVerification.Status verificationStatus() { return verification.status(user()); }
 @Inject AuthService auth;
 @org.eclipse.microprofile.config.inject.ConfigProperty(name="auth.rate.login-window",defaultValue="PT15M") java.time.Duration passwordWindow;
 public record PasswordChange(@jakarta.validation.constraints.NotNull @jakarta.validation.constraints.Size(max=1024) String currentPassword,
  @jakarta.validation.constraints.NotNull @jakarta.validation.constraints.Size(min=12,max=1024) String newPassword) {}
 @POST @Path("/me/password") @Consumes("application/json") public jakarta.ws.rs.core.Response password(@jakarta.validation.constraints.NotNull @jakarta.validation.Valid PasswordChange input) {
  user();
  // One counter with /auth/reauthenticate: both answer whether the current password is right.
  limiter.check("reauth:"+routing.request().remoteAddress().hostAddress(),10,passwordWindow);
  auth.changePassword(routing.request().getCookie(sessions.cookieName()).getValue(),input.currentPassword(),input.newPassword());
  return jakarta.ws.rs.core.Response.noContent().build();
 }
 @Inject PhoneVerifications phones;
 public record PhoneRequest(String phone) {}
 public record PhoneCode(String code) {}
 @POST @Path("/me/phone-verification") @Consumes("application/json") public jakarta.ws.rs.core.Response requestPhone(PhoneRequest input) {
  Features.require(Features.PHONE_VERIFICATION);
  phones.request(user(),input==null?null:input.phone()); return jakarta.ws.rs.core.Response.accepted().build();
 }
 @POST @Path("/me/phone-verification/confirm") @Consumes("application/json") public jakarta.ws.rs.core.Response confirmPhone(PhoneCode input) {
  Features.require(Features.PHONE_VERIFICATION);
  User u=user();
  limiter.check("phone-confirm:"+u.id,20,java.time.Duration.ofHours(1));
  return switch(phones.confirm(u,input==null?null:input.code())){
   case VERIFIED -> jakarta.ws.rs.core.Response.noContent().build();
   case WRONG_CODE -> throw new AuthProblem(400,"CODE_INVALID");
   case TOO_MANY_ATTEMPTS -> throw new AuthProblem(429,"CODE_ATTEMPTS");
   case INVALID -> throw new AuthProblem(400,"CODE_EXPIRED");
  };
 }
 @DELETE @Path("/me/phone-verification") public jakarta.ws.rs.core.Response removePhone() { Features.require(Features.PHONE_VERIFICATION); phones.remove(user()); return jakarta.ws.rs.core.Response.noContent().build(); }
 @GET @Path("/me") public ProfileDtos.Me me() { return profiles.me(user()); }
 @PATCH @Path("/me") @Consumes("application/json") public ProfileDtos.Me update(JsonNode input) { return profiles.update(user(),input); }
 @PATCH @Path("/me/profile") @Consumes("application/json") public ProfileDtos.Me patch(JsonNode input) { return profiles.patch(user(),input); }
 @PUT @Path("/me/contacts") @Consumes("application/json") public ProfileDtos.Me contacts(JsonNode input) { return profiles.contacts(user(),input); }
 @Inject pl.travelbuddy.PhotoStore photos;
 @GET @Path("/profiles/{id}/photos/{photo}") @Produces("image/jpeg")
 public java.io.File photo(@PathParam("id") UUID id,@PathParam("photo") UUID photo){
  if(!photo.equals(profiles.publicProfile(id).photo()))throw new NotFoundException();
  return photos.file(photo);
 }
 @GET @Path("/profiles/{id}") public ProfileDtos.PublicProfile get(@PathParam("id") UUID id) { return profiles.publicProfile(id); }
}
