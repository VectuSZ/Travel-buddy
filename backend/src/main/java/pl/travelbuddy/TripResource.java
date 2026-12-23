package pl.travelbuddy;
import jakarta.ws.rs.*;
import jakarta.inject.Inject;
import java.util.*;
import pl.travelbuddy.auth.*;
import io.vertx.ext.web.RoutingContext;
import com.fasterxml.jackson.databind.JsonNode;
@Path("/api/v1") @Produces("application/json")
public class TripResource {
 @Inject TripService service;
 @Inject SessionService sessions;
 @Inject RoutingContext routing;
 User user(){var c=routing.request().getCookie(sessions.cookieName());return sessions.require(c==null?null:c.getValue());}
 static final String VISIBLE="moderationStatus = 'VISIBLE' and organizerId in (select u.id from User u where u.status = 'ACTIVE')";
 public record SitemapEntry(UUID id,String slug,String contentLanguage,java.time.Instant updatedAt) {}
 public record SitemapRow(UUID id,String title,String contentLanguage,java.time.Instant updatedAt) {}
 @GET @Path("/sitemap-trips") public List<SitemapEntry> sitemap() {
  // trips.slug is not maintained; the canonical slug is derived from the title, as in TripView.
  return Trip.find("status in ('OPEN','CLOSED') and "+VISIBLE+" order by id")
      .project(SitemapRow.class).<SitemapRow>list().stream()
      .map(r->new SitemapEntry(r.id(),TripSearch.slug(r.title()),r.contentLanguage(),r.updatedAt())).toList();
 }
 @Inject PhotoStore photos;
 @GET @Path("/trips/{id}/photos/{photo}") @Produces("image/jpeg")
 public java.io.File photo(@PathParam("id") UUID id,@PathParam("photo") UUID photo){
  Trip t=Trip.findById(id);
  if(t==null || !Arrays.asList(t.photos).contains(photo))throw new NotFoundException();
  if(!Trip.find("id = ?1 and status in ('OPEN','CLOSED') and "+VISIBLE,id).firstResultOptional().isPresent()){
   var c=routing.request().getCookie(sessions.cookieName());
   if(c==null)throw new NotFoundException();
   try{if(!sessions.require(c.getValue()).id.equals(t.organizerId))throw new NotFoundException();}
   catch(AuthProblem expired){throw new NotFoundException();}
  }
  return photos.file(photo);
 }
 @Inject TripSearch search;
 @GET @Path("/trips") public TripSearch.Results list(@QueryParam("country") String country,@QueryParam("from") String from,@QueryParam("to") String to,@QueryParam("budgetMin") String min,@QueryParam("budgetMax") String max,@QueryParam("style") String style,@QueryParam("page") String page,@QueryParam("size") String size){return search.search(country,from,to,min,max,style,page,size);}
 @Inject ApplicationService applications;
 public record Details(@com.fasterxml.jackson.annotation.JsonUnwrapped TripView trip,long remainingPlaces) {}
 @GET @Path("/trips/{id}") public Details get(@PathParam("id") UUID id){
  Trip t=Trip.find("id = ?1 and status in ('OPEN','CLOSED') and "+VISIBLE,id).firstResult();
  if(t==null)throw new NotFoundException();return new Details(service.view(t),applications.remainingPlaces(t));
 }
 @GET @Path("/me/trips") public List<TripService.Owned> mine(){return service.mine(user());}
 @GET @Path("/me/trips/{id}") public TripView mine(@PathParam("id") UUID id){return service.mine(user(),id);}
 @POST @Path("/trips") @Consumes("application/json") public jakarta.ws.rs.core.Response create(JsonNode n){return jakarta.ws.rs.core.Response.status(201).entity(service.create(user(),n)).build();}
 @PATCH @Path("/trips/{id}") @Consumes("application/json") public TripView patch(@PathParam("id") UUID id,JsonNode n){return service.patch(user(),id,n);}
 /** The answer is the same whether or not the trip was reported. */
 @DELETE @Path("/trips/{id}") public jakarta.ws.rs.core.Response delete(@PathParam("id") UUID id){service.delete(user(),id);return jakarta.ws.rs.core.Response.noContent().build();}
 @POST @Path("/trips/{id}/publish") @Consumes("application/json") public TripView publish(@PathParam("id") UUID id,JsonNode n){return service.transition(user(),id,n,true);}
 @POST @Path("/trips/{id}/unpublish") @Consumes("application/json") public TripView unpublish(@PathParam("id") UUID id,JsonNode n){return service.unpublish(user(),id,n);}
 @POST @Path("/trips/{id}/close") @Consumes("application/json") public TripView close(@PathParam("id") UUID id,JsonNode n){return service.transition(user(),id,n,false);}
}
