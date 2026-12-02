package pl.travelbuddy;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import io.quarkus.scheduler.Scheduled;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import pl.travelbuddy.auth.AuthProblem;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;

@ApplicationScoped
public class PhotoStore {
 @Inject EntityManager em;
 @ConfigProperty(name="photos.directory",defaultValue=".travel-buddy-photos") String root;
 private Path directory() {
  UUID namespace=(UUID)em.createNativeQuery("SELECT id FROM {h-schema}photo_namespace",UUID.class).getSingleResult();
  return Path.of(root,namespace.toString());
 }
 private AuthProblem invalid(){return new AuthProblem(400,"INVALID_PHOTOS");}
 public UUID[] replace(JsonNode input,UUID[] existing,int limit){
  if(input==null || !input.isArray() || input.size()>limit)throw invalid();
  var next=new LinkedHashSet<UUID>();
  for(var item:input){
   if(!item.isTextual())throw invalid();
   String value=item.textValue();
   UUID id=Arrays.stream(existing).filter(old->old.toString().equals(value)).findFirst().orElse(null);
   if(id==null)id=save(value);
   if(!next.add(id))throw invalid();
  }
  return next.toArray(UUID[]::new);
 }
 private UUID save(String value){
  int comma=value.indexOf(',');
  if(comma<0 || comma>64 || !value.startsWith("data:image/") || value.length()-comma-1>6990508)throw invalid();
  byte[] bytes;
  try{bytes=Base64.getDecoder().decode(value.substring(comma+1));}catch(IllegalArgumentException e){throw invalid();}
  if(bytes.length>5242880)throw invalid();
  BufferedImage output;
  try(var stream=new MemoryCacheImageInputStream(new ByteArrayInputStream(bytes))){
   var readers=ImageIO.getImageReaders(stream);if(!readers.hasNext())throw invalid();
   var reader=readers.next();
   try{
    if(!Set.of("jpeg","png","webp").contains(reader.getFormatName().toLowerCase(Locale.ROOT)))throw invalid();
    reader.setInput(stream,true,true);
    int w=reader.getWidth(0),h=reader.getHeight(0);
    if(w<=0 || h<=0 || (long)w*h>32000000)throw invalid();
    var param=reader.getDefaultReadParam();
    int sample=Math.max(1,Math.max(w,h)/1600);
    param.setSourceSubsampling(sample,sample,0,0);
    var source=reader.read(0,param);
    double scale=Math.min(1,1600.0/Math.max(w,h));
    output=new BufferedImage(Math.max(1,(int)(w*scale)),Math.max(1,(int)(h*scale)),BufferedImage.TYPE_INT_RGB);
    var g=output.createGraphics();
    try{g.setColor(Color.WHITE);g.fillRect(0,0,output.getWidth(),output.getHeight());g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);g.drawImage(source,0,0,output.getWidth(),output.getHeight(),null);}finally{g.dispose();}
   }finally{reader.dispose();}
  }catch(IOException | IllegalArgumentException e){throw invalid();}
  UUID id=UUID.randomUUID();
  try{var dir=Files.createDirectories(directory());try(var out=Files.newOutputStream(dir.resolve(id+".jpg"),StandardOpenOption.CREATE_NEW)){ImageIO.write(output,"jpeg",out);}}
  catch(IOException e){throw new UncheckedIOException(e);}
  return id;
 }
 public File file(UUID id){return directory().resolve(id+".jpg").toFile();}
 @Scheduled(every="1h",concurrentExecution=Scheduled.ConcurrentExecution.SKIP)
 @Transactional public void clean() throws IOException {
  var dir=directory();if(!Files.isDirectory(dir))return;
  try(var entries=Files.newDirectoryStream(dir,"*.jpg")){
   for(Path path:entries){
    if(Files.getLastModifiedTime(path).toInstant().isAfter(Instant.now().minusSeconds(3600)))continue;
    UUID id=UUID.fromString(path.getFileName().toString().replace(".jpg",""));
    var used=em.createNativeQuery("SELECT EXISTS(SELECT 1 FROM {h-schema}trips WHERE :id=ANY(photos) UNION ALL SELECT 1 FROM {h-schema}trip_proposals WHERE :id=ANY(photos) UNION ALL SELECT 1 FROM {h-schema}traveler_profiles WHERE photo=:id)",Boolean.class).setParameter("id",id).getSingleResult();
    if(Boolean.FALSE.equals(used))Files.deleteIfExists(path);
   }
  }
 }
}
