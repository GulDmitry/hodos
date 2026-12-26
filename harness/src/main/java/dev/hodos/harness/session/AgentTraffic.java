package dev.hodos.harness.session;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

// The session's background agents still running: launched by the Agent tool, answered with their
// agent id, and not yet notified as finished.
final class AgentTraffic {

  private static final String INTERIM = "background work of its own";
  private static final Pattern AGENT_ID = Pattern.compile("agentId: (\\w+)");
  private static final Pattern STOPPED_ID = Pattern.compile("Successfully stopped task: (\\w+)");
  private static final Pattern NOTIFIED_ID = Pattern.compile("<(?:task-id|tool-use-id)>(\\w+)</");

  private final JsonMapper mapper = JsonMapper.builder().build();

  int running(List<String> lines) {
    List<String> launched = new ArrayList<>();
    Map<String, String> agentIds = new HashMap<>();
    List<String> finished = new ArrayList<>();
    for (String line : lines) {
      JsonNode node = read(line);
      JsonNode content = node.path("message").path("content");
      switch (node.path("type").asString("")) {
        case "assistant" -> launched.addAll(launches(content));
        case "user" -> {
          agentIds.putAll(answers(content));
          finished.addAll(notified(content));
          finished.addAll(stopped(content));
        }
        case "queue-operation" -> finished.addAll(notified(node.path("content")));
        case null, default -> {}
      }
    }
    return (int)
        launched.stream()
            .filter(agentIds::containsKey)
            .filter(id -> !finished.contains(id) && !finished.contains(agentIds.get(id)))
            .count();
  }

  private JsonNode read(String line) {
    try {
      return mapper.readTree(line);
    } catch (JacksonException _) {
      return mapper.createObjectNode();
    }
  }

  private static List<String> launches(JsonNode content) {
    List<String> ids = new ArrayList<>();
    for (JsonNode block : content) {
      if ("Agent".equals(block.path("name").asString(""))
          && "true".equalsIgnoreCase(block.path("input").path("run_in_background").asString(""))) {
        ids.add(block.path("id").asString(""));
      }
    }
    return ids;
  }

  private static Map<String, String> answers(JsonNode content) {
    Map<String, String> ids = new HashMap<>();
    for (JsonNode block : content) {
      Matcher match = AGENT_ID.matcher(block.path("content").toString());
      if ("tool_result".equals(block.path("type").asString("")) && match.find()) {
        ids.put(block.path("tool_use_id").asString(""), match.group(1));
      }
    }
    return ids;
  }

  // An agent stopped after an interim notice gets no final one.
  private static List<String> stopped(JsonNode content) {
    List<String> ids = new ArrayList<>();
    for (JsonNode block : content) {
      Matcher match = STOPPED_ID.matcher(block.path("content").toString());
      if ("tool_result".equals(block.path("type").asString("")) && match.find()) {
        ids.add(match.group(1));
      }
    }
    return ids;
  }

  private static List<String> notified(JsonNode content) {
    String body = content.isString() ? content.asString() : "";
    List<String> ids = new ArrayList<>();
    if (body.startsWith("<task-notification>") && !body.contains(INTERIM)) {
      Matcher match = NOTIFIED_ID.matcher(body);
      while (match.find()) {
        ids.add(match.group(1));
      }
    }
    return ids;
  }
}
