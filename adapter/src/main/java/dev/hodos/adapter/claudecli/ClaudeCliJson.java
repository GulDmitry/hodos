package dev.hodos.adapter.claudecli;

import dev.hodos.core.port.Conversation;
import dev.hodos.core.port.Message;
import dev.hodos.core.port.Prompt;
import dev.hodos.core.port.ToolCall;
import dev.hodos.core.port.ToolDefinition;
import dev.hodos.core.port.ToolResult;
import dev.hodos.core.port.Turn;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

final class ClaudeCliJson {

  private static final String TOOL = "tool";
  private static final String TEXT = "text";
  private static final String TYPE = "type";
  private static final String STRING = "string";
  private static final String USAGE = "usage";
  private static final String DESCRIPTION = "description";
  private static final String RULE =
      "Reply with the JSON object alone, no prose; a tool call names one tool.";

  private static final String NOT_SESSION_TOOLS =
      "The tools below are not session tools and cannot be called as such: the only reply is the"
          + " JSON object, its `tool` field naming one of them and its other fields their params;"
          + " the next message holds its result.";

  private final JsonMapper mapper = JsonMapper.builder().build();

  String schema(Conversation conversation) {
    ObjectNode root = mapper.createObjectNode().put(TYPE, "object");
    ObjectNode properties = root.putObject("properties");
    if (conversation.tools().isEmpty()) {
      properties.putObject(TEXT).put(TYPE, STRING);
      root.putArray("required").add(TEXT);
    } else {
      properties
          .putObject(TOOL)
          .put(TYPE, STRING)
          .put(DESCRIPTION, names(conversation.tools(), _ -> true));
      conversation.tools().stream()
          .flatMap(tool -> tool.parameters().stream())
          .distinct()
          .forEach(parameter -> {
            ObjectNode property = properties.putObject(parameter);
            if (conversation.tools().stream().anyMatch(tool -> tool.lists().contains(parameter))) {
              property.put(TYPE, "array").putObject("items").put(TYPE, STRING);
            } else {
              property.put(TYPE, STRING);
            }
            property.put(
                DESCRIPTION,
                names(conversation.tools(), tool -> tool.parameters().contains(parameter)));
          });
      root.putArray("required").add(TOOL);
    }
    root.put("additionalProperties", false);
    return mapper.writeValueAsString(root);
  }

  private static String names(List<ToolDefinition> tools, Predicate<ToolDefinition> taking) {
    return tools.stream()
        .filter(taking)
        .map(ToolDefinition::name)
        .collect(Collectors.joining(", ", "of ", ""));
  }

  String system(Conversation conversation) {
    String notice = conversation.tools().isEmpty() ? "" : NOT_SESSION_TOOLS + "\n";
    return conversation.tools().stream()
        .map(ClaudeCliJson::line)
        .collect(Collectors.joining("\n", conversation.system() + "\n" + RULE + "\n" + notice, ""))
        .strip();
  }

  String prompt(Conversation conversation) {
    return conversation.messages().stream()
        .map(ClaudeCliJson::line)
        .filter(line -> !line.isEmpty())
        .collect(Collectors.joining("\n"));
  }

  private static String line(Message message) {
    return switch (message) {
      case null -> "";
      case Prompt prompt -> "task: " + prompt.text();
      case ToolResult result -> "result: " + result.text();
      case Turn turn ->
          turn.calls().isEmpty()
              ? (turn.text().isBlank() ? "" : "you: " + turn.text())
              : turn.calls().stream().map(ClaudeCliJson::line).collect(Collectors.joining("\n"));
    };
  }

  private static String line(ToolDefinition tool) {
    return "tool="
        + tool.name()
        + " params="
        + String.join(",", tool.parameters())
        + " desc="
        + tool.description();
  }

  private static String line(ToolCall call) {
    return call.arguments().entrySet().stream()
        .map(entry -> entry.getKey() + "=" + entry.getValue())
        .collect(Collectors.joining(" ", "you: tool=" + call.tool() + " ", ""))
        .strip();
  }

  Optional<Turn> turn(String output, Conversation conversation) {
    JsonNode envelope;
    try {
      envelope = mapper.readTree(output);
    } catch (JacksonException _) {
      return Optional.empty();
    }
    JsonNode answer = answer(envelope);
    if (envelope.path("is_error").asBoolean(false) || !answer.isObject()) {
      return Optional.empty();
    }
    JsonNode usage = envelope.path(USAGE);
    int input = usage.path("input_tokens").asInt(0);
    int cacheWritten = usage.path("cache_creation_input_tokens").asInt(0);
    int cacheRead = usage.path("cache_read_input_tokens").asInt(0);
    int written = usage.path("output_tokens").asInt(0);
    if (conversation.tools().isEmpty()) {
      return Optional.of(
          new Turn(
              answer.path(TEXT).asString(""), List.of(), input, written, cacheWritten, cacheRead));
    }
    Map<String, String> arguments = new TreeMap<>();
    answer
        .properties()
        .forEach(entry -> {
          if (!TOOL.equals(entry.getKey())) {
            arguments.put(entry.getKey(), argument(entry.getValue()));
          }
        });
    long earlier = conversation.messages().stream().filter(Turn.class::isInstance).count();
    return Optional.of(
        new Turn(
            "",
            List.of(
                new ToolCall("call-" + (earlier + 1), answer.path(TOOL).asString(""), arguments)),
            input,
            written,
            cacheWritten,
            cacheRead));
  }

  private static String argument(JsonNode value) {
    return value.isArray()
        ? value.valueStream().map(each -> each.asString("")).collect(Collectors.joining("\n"))
        : value.asString("");
  }

  String failure(String output) {
    try {
      JsonNode envelope = mapper.readTree(output);
      return envelope.path("subtype").asString("")
          + " "
          + envelope.path("result").asString(envelope.path("api_error_status").asString(""));
    } catch (JacksonException _) {
      return "";
    }
  }

  private JsonNode answer(JsonNode envelope) {
    JsonNode structured = envelope.path("structured_output");
    if (structured.isObject()) {
      return structured;
    }
    try {
      return mapper.readTree(envelope.path("result").asString(""));
    } catch (JacksonException _) {
      return mapper.missingNode();
    }
  }
}
