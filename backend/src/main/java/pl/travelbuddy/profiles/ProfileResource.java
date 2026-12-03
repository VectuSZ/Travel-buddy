package pl.travelbuddy.profiles;
import pl.travelbuddy.auth.*;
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
