package pl.travelbuddy.profiles;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import pl.travelbuddy.auth.AuthProblem;
import pl.travelbuddy.shared.Vocabulary;
import java.util.*;

/**
 * Stage 8B profile preferences (PLAN-8 §7.2). All optional. Each field is either public
 * or "comparison only" (visible to the owner and, from 8G, to organizers of trips the user applied to).
 */
public final class Preferences {
 private Preferences() {}
 static final ObjectMapper JSON = new ObjectMapper();
 record Field(Set<String> codes, int maxItems, boolean list, boolean scale) {}
 static Field one(String... codes) { return new Field(Set.of(codes), 1, false, false); }
 static Field many(int max, String... codes) { return new Field(Set.of(codes), max, true, false); }
 public static final Map<String, Field> FIELDS = Map.ofEntries(
  Map.entry("motivations", many(5, "discovery", "adventure", "nature", "rest", "meeting_people", "local_culture", "personal_growth", "low_cost", "independence")),
  Map.entry("pace", one("calm", "moderate", "intense")),
  Map.entry("activityLevel", one("low", "medium", "high")),
  Map.entry("experience", one("beginner", "intermediate", "experienced")),
  Map.entry("organizationStyle", one("self_full", "together", "mixed", "others_organize")),
  Map.entry("groupRole", one("co_decide", "single_coordinator", "selected_influence", "assigned_tasks", "join_ready")),
  Map.entry("togetherScale", new Field(Set.of(), 1, false, true)),
  Map.entry("groupSize", one("two", "three_four", "five_six", "seven_ten", "depends")),
  Map.entry("meetBefore", many(4, "in_person", "text", "video", "joint_planning")),
  Map.entry("spendingLevel", one("saving", "moderate", "comfort")),
  Map.entry("accommodationStandard", one("camping", "campervan", "hostel", "room_apartment", "hotel")));

 static String errorCode(String field) { return "PREFERENCE_" + field.replaceAll("([A-Z])", "_$1").toUpperCase(Locale.ROOT); }

 /** Normalizes a full replacement object; null, empty lists and missing keys mean "not set". */
 public static String normalize(JsonNode input) {
  if (input == null || !input.isObject()) throw new AuthProblem(400, "INVALID_PREFERENCES");
  ObjectNode out = JSON.createObjectNode();
  for (Iterator<String> it = input.fieldNames(); it.hasNext(); ) {
   String key = it.next(); Field f = FIELDS.get(key);
   if (f == null) throw new AuthProblem(400, "INVALID_PREFERENCES");
   JsonNode value = input.get(key);
   if (value == null || value.isNull()) continue;
   if (f.scale()) out.put(key, Vocabulary.scale(value, 1, 5, errorCode(key)));
   else if (f.list()) {
    String[] codes = Vocabulary.codes(value, f.codes(), 0, f.maxItems(), errorCode(key));
    if (codes.length > 0) { var arr = out.putArray(key); for (String c : codes) arr.add(c); }
   } else out.put(key, Vocabulary.code(value, f.codes(), errorCode(key)));
  }
  return out.toString();
 }

 public static String[] publicFields(JsonNode input) {
  return Vocabulary.codes(input, FIELDS.keySet(), 0, FIELDS.size(), "PUBLIC_PREFERENCES");
 }

 public static Map<String, Object> read(String json) {
  try { return json == null ? Map.of() : JSON.readValue(json, new com.fasterxml.jackson.core.type.TypeReference<LinkedHashMap<String, Object>>() {}); }
  catch (java.io.IOException e) { throw new IllegalStateException(e); }
 }

 /** Only fields the owner marked public; everything else stays "comparison only". */
 public static Map<String, Object> visible(String json, String[] publicFields) {
  Map<String, Object> all = read(json), out = new LinkedHashMap<>();
  for (String f : publicFields == null ? new String[0] : publicFields) if (all.containsKey(f)) out.put(f, all.get(f));
  return out;
 }
}
