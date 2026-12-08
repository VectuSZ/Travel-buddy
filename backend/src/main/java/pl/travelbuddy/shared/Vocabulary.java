package pl.travelbuddy.shared;

import com.fasterxml.jackson.databind.JsonNode;
import pl.travelbuddy.auth.AuthProblem;
import java.util.*;

/**
 * Shared validation of stable dictionary codes. Labels live in the frontend i18n files,
 * so extending a list needs no migration. Errors use the existing "INVALID_<FIELD>" codes.
 */
public final class Vocabulary {
 private Vocabulary() {}

 public static AuthProblem invalid(String field) { return new AuthProblem(400, "INVALID_" + field); }

 /** Distinct list of known codes, preserving order; size between min and max. */
 public static String[] codes(JsonNode node, Set<String> allowed, int min, int max, String field) {
  if (node == null || !node.isArray() || node.size() > 32) throw invalid(field);
  Set<String> result = new LinkedHashSet<>();
  for (JsonNode item : node) {
   if (!item.isTextual() || !allowed.contains(item.textValue())) throw invalid(field);
   result.add(item.textValue());
  }
  if (result.size() < min || result.size() > max) throw invalid(field);
  return result.toArray(String[]::new);
 }

 /** Single optional code; JSON null clears the value. */
 public static String code(JsonNode node, Set<String> allowed, String field) {
  if (node == null || node.isNull()) return null;
  if (!node.isTextual() || !allowed.contains(node.textValue())) throw invalid(field);
  return node.textValue();
 }

 /** Optional integer on a closed scale, e.g. 1–5; JSON null clears the value. */
 public static Short scale(JsonNode node, int min, int max, String field) {
  if (node == null || node.isNull()) return null;
  if (!node.isIntegralNumber() || node.intValue() < min || node.intValue() > max) throw invalid(field);
  return (short) node.intValue();
 }
}
