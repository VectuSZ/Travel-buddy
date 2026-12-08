package pl.travelbuddy.shared;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import pl.travelbuddy.auth.AuthProblem;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
class VocabularyTest {
 final ObjectMapper json=new ObjectMapper();
 final Set<String> pace=Set.of("calm","moderate","intense");
 @Test void listsAreDistinctKnownAndBounded()throws Exception{
  assertArrayEquals(new String[]{"calm","intense"},Vocabulary.codes(json.readTree("[\"calm\",\"intense\",\"calm\"]"),pace,1,2,"PACE"));
  assertArrayEquals(new String[0],Vocabulary.codes(json.readTree("[]"),pace,0,2,"PACE"));
  for(String bad:new String[]{"[]","[\"fast\"]","[1]","\"calm\"","[\"calm\",\"moderate\",\"intense\"]"})
   assertEquals("INVALID_PACE",assertThrows(AuthProblem.class,()->Vocabulary.codes(json.readTree(bad),pace,1,2,"PACE")).getMessage());
  assertThrows(AuthProblem.class,()->Vocabulary.codes(null,pace,0,2,"PACE"));
 }
 @Test void singleCodesAndScalesAcceptNull()throws Exception{
  assertEquals("calm",Vocabulary.code(json.readTree("\"calm\""),pace,"PACE"));
  assertNull(Vocabulary.code(json.readTree("null"),pace,"PACE"));
  assertNull(Vocabulary.code(null,pace,"PACE"));
  assertThrows(AuthProblem.class,()->Vocabulary.code(json.readTree("\"CALM\""),pace,"PACE"));
  assertEquals((short)3,Vocabulary.scale(json.readTree("3"),1,5,"TOGETHER"));
  assertNull(Vocabulary.scale(json.readTree("null"),1,5,"TOGETHER"));
  for(String bad:new String[]{"0","6","2.5","\"3\""})assertThrows(AuthProblem.class,()->Vocabulary.scale(json.readTree(bad),1,5,"TOGETHER"));
 }
}
