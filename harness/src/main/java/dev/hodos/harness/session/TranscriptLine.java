package dev.hodos.harness.session;

import dev.hodos.harness.session.Event.Turn;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import java.util.OptionalLong;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

// Claude Code's transcript format: one JSON object a line; a line that is no object is skipped.
final class TranscriptLine {

  private static final String TEXT = "text";
  private static final String TOOL_RESULT = "tool_result";

  private static final String OPEN_QUESTIONS = "OPEN QUESTIONS:";

  private final JsonMapper mapper = JsonMapper.builder().build();

  Optional<Event> read(String line) {
    JsonNode node;
    try {
      node = mapper.readTree(line);
    } catch (JacksonException _) {
      return Optional.empty();
    }
    return node != null && node.isObject() ? Optional.of(event(node)) : Optional.empty();
  }

  private static Event event(JsonNode node) {
    String type = node.path("type").asString("");
    JsonNode content = node.path("message").path("content");
    boolean owner =
        "user".equals(type) && !node.path("isMeta").asBoolean(false) && ownerContent(content);
    return new Event(
        type,
        time(node.path("timestamp").asString("")),
        turn(type, owner, node, content),
        "assistant".equals(type)
            ? tokens(node.path("message").path("usage"))
            : OptionalLong.empty(),
        queued(type, node),
        node.path("isApiErrorMessage").asBoolean(false)
            ? Optional.of(text(content).strip())
            : Optional.empty());
  }

  private static Turn turn(String type, boolean owner, JsonNode node, JsonNode content) {
    if (owner) {
      return "human".equals(node.path("origin").path("kind").asString("human"))
              && !notice(text(content))
          ? Turn.HUMAN
          : Turn.OWNER;
    }
    if (!"assistant".equals(type) || text(content).isBlank()) {
      return Turn.NONE;
    }
    return text(content).lines().map(String::strip).anyMatch(TranscriptLine::question)
        ? Turn.ASK
        : Turn.REPLY;
  }

  private static boolean question(String line) {
    if (line.startsWith(OPEN_QUESTIONS)) {
      String rest = line.substring(OPEN_QUESTIONS.length()).strip();
      return !rest.isEmpty() && !rest.startsWith("none") && !rest.startsWith("None");
    }
    return line.endsWith("?");
  }

  // A notification, a reminder, an agent's message or the loop's own prompt is no owner's word.
  static boolean notice(String text) {
    String head = text.strip();
    return head.startsWith("<task-notification")
        || head.startsWith("<system-reminder")
        || head.startsWith("<agent-message")
        || head.contains("/local/loop/prompt.md");
  }

  private static String text(JsonNode content) {
    if (content.isString()) {
      return content.asString();
    }
    StringBuilder text = new StringBuilder();
    for (JsonNode block : content) {
      if (TEXT.equals(block.path("type").asString(""))) {
        text.append(block.path("text").asString(""));
      }
    }
    return text.toString();
  }

  private static boolean ownerContent(JsonNode content) {
    if (content.isString()) {
      return true;
    }
    if (!content.isArray()) {
      return false;
    }
    for (JsonNode block : content) {
      if (TOOL_RESULT.equals(block.path("type").asString(""))) {
        return false;
      }
    }
    return true;
  }

  private static OptionalLong tokens(JsonNode usage) {
    if (!usage.isObject() || usage.isEmpty()) {
      return OptionalLong.empty();
    }
    return OptionalLong.of(
        usage.path("input_tokens").asLong(0)
            + usage.path("cache_read_input_tokens").asLong(0)
            + usage.path("cache_creation_input_tokens").asLong(0));
  }

  private static Optional<String> queued(String type, JsonNode node) {
    if (!"queue-operation".equals(type) || !"enqueue".equals(node.path("operation").asString(""))) {
      return Optional.empty();
    }
    JsonNode content = node.path("content");
    return content.isString() ? Optional.of(content.asString()) : Optional.empty();
  }

  private static Optional<Instant> time(String timestamp) {
    try {
      return timestamp.isEmpty() ? Optional.empty() : Optional.of(Instant.parse(timestamp));
    } catch (DateTimeParseException _) {
      return Optional.empty();
    }
  }
}
