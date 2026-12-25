package dev.hodos.harness.budget;

import dev.hodos.harness.budget.UsageReport.Window;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

// `codexbar usage --provider claude --json`: a list whose first entry's usage holds the session
// window as primary and the weekly one as secondary.
final class UsageReports {

  private final JsonMapper mapper = JsonMapper.builder().build();

  UsageReport parse(String raw) {
    JsonNode usage = field(first(tree(raw)), "usage");
    return new UsageReport(
        window(field(usage, "primary")),
        window(field(usage, "secondary")),
        JsonText.text(usage.path("updatedAt")));
  }

  private Window window(JsonNode node) {
    JsonNode used = field(node, "usedPercent");
    if (!used.isNumber()) {
      throw unexpected("usedPercent is " + used);
    }
    return new Window(
        JsonText.percent(used),
        JsonText.text(node.path("resetsAt")),
        JsonText.text(node.path("resetDescription")));
  }

  private JsonNode tree(String raw) {
    try {
      return mapper.readTree(raw);
    } catch (JacksonException _) {
      throw unexpected("not JSON");
    }
  }

  private static JsonNode first(JsonNode node) {
    if (!node.isArray() || node.isEmpty()) {
      throw unexpected("not a list of providers");
    }
    return node.get(0);
  }

  private static JsonNode field(JsonNode node, String key) {
    JsonNode value = node.path(key);
    if (value.isMissingNode()) {
      throw unexpected("no " + key);
    }
    return value;
  }

  private static Unreadable unexpected(String cause) {
    return new Unreadable("hodos-loop --limits: unexpected codexbar output (" + cause + ")");
  }
}
