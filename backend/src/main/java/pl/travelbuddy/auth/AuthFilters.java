package pl.travelbuddy.auth;
import jakarta.ws.rs.container.*;
import jakarta.ws.rs.ext.Provider;
import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import org.eclipse.microprofile.config.inject.ConfigProperty;
@Provider @Priority(Priorities.AUTHENTICATION - 100)
public class AuthFilters implements ContainerRequestFilter, ContainerResponseFilter {
 @ConfigProperty(name="auth.frontend-url") String origin;
 private boolean auth(ContainerRequestContext r) { String p=r.getUriInfo().getPath().replaceFirst("^/", ""); return p.equals("api/v1/reports") || p.startsWith("api/v1/reports/") || p.startsWith("api/v1/admin/") || p.startsWith("api/v1/applications/") || p.equals("api/v1/trips") || p.startsWith("api/v1/trips/") || p.startsWith("api/v1/auth/") || p.equals("api/v1/me") || p.startsWith("api/v1/me/") || p.startsWith("api/v1/profiles/"); }
 @Override public void filter(ContainerRequestContext r) {
  if (auth(r) && !java.util.Set.of("GET","HEAD","OPTIONS").contains(r.getMethod())) {
   if (!origin.equals(r.getHeaderString("Origin"))) { r.abortWith(Problems.response(403,"ORIGIN_REJECTED")); return; }
   if (!Tokens.valid(r.getHeaderString("X-CSRF-TOKEN"))) { r.abortWith(Problems.response(403,"CSRF_INVALID")); return; }
   limitBody(r);
  }
 }
 // Photo writes carry base64 data. Keep the existing request limit for other APIs,
 // including chunked requests without a Content-Length header.
 private void limitBody(ContainerRequestContext request) {
  if(!request.hasEntity())return;
  String path=request.getUriInfo().getPath().replaceFirst("^/","");
  boolean tripPhoto=("POST".equals(request.getMethod()) && path.equals("api/v1/trips"))
      || ("PATCH".equals(request.getMethod()) && path.matches("api/v1/trips/[0-9a-fA-F-]+"));
  boolean profilePhoto="PATCH".equals(request.getMethod()) && (path.equals("api/v1/me/profile") || path.equals("api/v1/me"));
  if(tripPhoto || profilePhoto)return;
  try{
   byte[] body=request.getEntityStream().readNBytes(16385);
   if(body.length>16384)request.abortWith(Problems.response(413,"REQUEST_TOO_LARGE"));
   else request.setEntityStream(new java.io.ByteArrayInputStream(body));
  }catch(java.io.IOException e){request.abortWith(Problems.response(400,"INVALID_INPUT"));}
 }
 @Override public void filter(ContainerRequestContext r, ContainerResponseContext s) {
  if (!auth(r)) return;
  s.getHeaders().putSingle("Cache-Control", r.getUriInfo().getPath().contains("/auth/") ? "no-store" : "private, no-store");
  s.getHeaders().putSingle("Referrer-Policy","no-referrer");
  if (s.getStatus()>=400 && !(s.getEntity() instanceof Problems.Body)) {
   String code=s.getStatus()>=500 ? "INTERNAL_ERROR"
    : s.getStatus()==400 && !s.hasEntity() ? "CSRF_INVALID" : "VALIDATION_FAILED";
   if (code.equals("CSRF_INVALID")) s.setStatus(403);
   s.setEntity(new Problems.Body("about:blank",s.getStatus(),code));
   s.getHeaders().putSingle("Content-Type","application/problem+json");
  }
 }
}
