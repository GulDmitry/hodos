package dev.hodos.adapter.mcp;

import java.util.ArrayList;
import java.util.List;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

public final class Limits {

  private static final int INSTRUCTIONS = 2000;
  private static final int DESCRIPTION = 600;

  private final JsonMapper mapper = JsonMapper.builder().build();

  public List<String> failures(List<String> answers) {
    List<String> failures = new ArrayList<>();
    String instructions = result(answers, 1).path("instructions").asString("");
    if (instructions.isEmpty() || instructions.length() > INSTRUCTIONS) {
      failures.add(
          "the instructions hold "
              + instructions.length()
              + " characters, not 1 to "
              + INSTRUCTIONS);
    }
    failures.addAll(longDescriptions(result(answers, 2)));
    failures.addAll(refusals(result(answers, 3), result(answers, 4)));
    return failures;
  }

  private static List<String> longDescriptions(JsonNode tools) {
    List<String> failures = new ArrayList<>();
    for (JsonNode tool : tools.path("tools")) {
      int length = tool.path("description").asString("").length();
      if (length > DESCRIPTION) {
        failures.add(
            "the tool `"
                + tool.path("name").asString("")
                + "` has a description of "
                + length
                + " characters, past "
                + DESCRIPTION);
      }
    }
    return failures;
  }

  private static List<String> refusals(JsonNode index, JsonNode check) {
    List<String> failures = new ArrayList<>();
    if (index.isMissingNode() || index.path("isError").asBoolean(true)) {
      failures.add("the tool `index` refused: " + index.path("content"));
    }
    String found = check.path("content").path(0).path("text").asString("");
    if (check.isMissingNode()
        || check.path("isError").asBoolean(true)
        || !"No finding.\n".equals(found)) {
      failures.add("the tool `check` finds:\n" + found);
    }
    return failures;
  }

  private JsonNode result(List<String> answers, int id) {
    return answers.stream()
        .map(mapper::readTree)
        .filter(answer -> answer.path("id").asInt(-1) == id)
        .findFirst()
        .map(answer -> answer.path("result"))
        .orElseGet(mapper::missingNode);
  }
}
