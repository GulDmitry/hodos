package dev.hodos.adapter.anthropic;

import dev.hodos.adapter.http.ModelEndpoint;
import dev.hodos.adapter.http.ToolJson;
import dev.hodos.core.port.Conversation;
import dev.hodos.core.port.Message;
import dev.hodos.core.port.Prompt;
import dev.hodos.core.port.ToolCall;
import dev.hodos.core.port.ToolResult;
import dev.hodos.core.port.Turn;
import java.util.ArrayList;
import java.util.List;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

final class MessagesJson {

  private static final String CONTENT = "content";
  private static final String TYPE = "type";
  private static final String TEXT = "text";
  private static final String USER = "user";
  private static final String ASSISTANT = "assistant";

  private final JsonMapper mapper = JsonMapper.builder().build();
  private final ToolJson tools = new ToolJson();

  String request(String model, Conversation conversation) {
    ObjectNode root = mapper.createObjectNode();
    root.put("model", model).put("max_tokens", ModelEndpoint.OUTPUT_TOKENS);
    root.putArray("system")
        .addObject()
        .put(TYPE, TEXT)
        .put(TEXT, conversation.system())
        .putObject("cache_control")
        .put(TYPE, "ephemeral");
    ArrayNode messages = root.putArray("messages");
    String role = "";
    ArrayNode blocks = mapper.createArrayNode();
    for (Message message : conversation.messages()) {
      String next = message instanceof Turn ? ASSISTANT : USER;
      ArrayNode added = blocks(message);
      if (added.isEmpty()) {
        continue;
      }
      if (!next.equals(role)) {
        role = next;
        blocks = messages.addObject().put("role", role).putArray(CONTENT);
      }
      blocks.addAll(added);
    }
    if (!conversation.tools().isEmpty()) {
      ArrayNode offered = root.putArray("tools");
      conversation
          .tools()
          .forEach(tool -> {
            ObjectNode each = offered.addObject();
            each.put("name", tool.name()).put("description", tool.description());
            tools.schema(tool, each.putObject("input_schema"));
          });
    }
    return mapper.writeValueAsString(root);
  }

  Turn turn(String body, ModelEndpoint endpoint) {
    JsonNode root;
    try {
      root = mapper.readTree(body);
    } catch (JacksonException e) {
      throw endpoint.failed("answered no JSON", e);
    }
    StringBuilder text = new StringBuilder();
    List<ToolCall> calls = new ArrayList<>();
    root.path(CONTENT).forEach(block -> block(block, text, calls));
    JsonNode usage = root.path("usage");
    return new Turn(
        text.toString(),
        calls,
        usage.path("input_tokens").asInt(0),
        usage.path("output_tokens").asInt(0),
        usage.path("cache_creation_input_tokens").asInt(0),
        usage.path("cache_read_input_tokens").asInt(0));
  }

  private void block(JsonNode block, StringBuilder text, List<ToolCall> calls) {
    switch (block.path(TYPE).asString("")) {
      case TEXT -> text.append(block.path(TEXT).asString(""));
      case "tool_use" ->
          calls.add(
              new ToolCall(
                  block.path("id").asString(""),
                  block.path("name").asString(""),
                  tools.arguments(block.path("input"))));
      case null, default -> {}
    }
  }

  private ArrayNode blocks(Message message) {
    ArrayNode blocks = mapper.createArrayNode();
    switch (message) {
      case Prompt prompt -> blocks.addObject().put(TYPE, TEXT).put(TEXT, prompt.text());
      case ToolResult result ->
          blocks
              .addObject()
              .put(TYPE, "tool_result")
              .put("tool_use_id", result.call())
              .put(CONTENT, result.text());
      case null -> {}
      case Turn turn -> {
        if (!turn.text().isBlank()) {
          blocks.addObject().put(TYPE, TEXT).put(TEXT, turn.text());
        }
        turn.calls()
            .forEach(call -> {
              ObjectNode input =
                  blocks
                      .addObject()
                      .put(TYPE, "tool_use")
                      .put("id", call.id())
                      .put("name", call.tool())
                      .putObject("input");
              call.arguments().forEach(input::put);
            });
      }
    }
    return blocks;
  }
}
