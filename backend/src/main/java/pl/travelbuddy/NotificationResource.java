package pl.travelbuddy;

import io.vertx.ext.web.RoutingContext;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import pl.travelbuddy.auth.SessionService;
import java.util.*;

@Path("/api/v1/me/notifications")
@Produces("application/json")
public class NotificationResource {
 @Inject EntityManager em;
 @Inject RoutingContext routing;
 @Inject SessionService sessions;

 UUID recipient(){
  var cookie=routing.request().getCookie(sessions.cookieName());
  return sessions.require(cookie==null?null:cookie.getValue()).id;
 }
 public record Item(long id,UUID tripId,String title,String kind,String createdAt,boolean unread){}
 @GET public List<Item> inbox(){
  List<Object[]> rows=em.createNativeQuery("""
   SELECT n.id,n.trip_id,t.title,n.kind,n.created_at,n.read_at IS NULL
   FROM {h-schema}notifications n JOIN {h-schema}trips t ON t.id=n.trip_id
   WHERE n.recipient=:user ORDER BY n.id DESC
   """,Object[].class).setParameter("user",recipient()).getResultList();
  return rows.stream().map(r->new Item(((Number)r[0]).longValue(),(UUID)r[1],(String)r[2],(String)r[3],r[4].toString(),(boolean)r[5])).toList();
 }
 @POST @Path("/{id}/read") @Transactional public void read(@PathParam("id") long id){
  em.createNativeQuery("UPDATE {h-schema}notifications SET read_at=now() WHERE recipient=:user AND id=:id AND read_at IS NULL")
   .setParameter("user",recipient()).setParameter("id",id).executeUpdate();
 }
 @POST @Path("/read-all") @Transactional public void readAll(){
  em.createNativeQuery("UPDATE {h-schema}notifications SET read_at=now() WHERE recipient=:user AND read_at IS NULL")
   .setParameter("user",recipient()).executeUpdate();
 }
}
