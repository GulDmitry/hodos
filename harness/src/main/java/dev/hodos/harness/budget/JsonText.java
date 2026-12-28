package dev.hodos.harness.budget;

import org.jspecify.annotations.Nullable;
import tools.jackson.databind.JsonNode;

// The JSON values codexbar and the budget file hold; JSON null and a missing key are one.
final class JsonText {

  private JsonText() {}

  static Percent percent(JsonNode node) {
    return node.isIntegralNumber()
        ? Percent.integer(node.longValue())
        : Percent.real(node.doubleValue());
  }

  static @Nullable String text(JsonNode node) {
    if (node.isMissingNode() || node.isNull()) {
      return null;
    }
    return node.isString() ? node.asString() : node.toString();
  }
}
