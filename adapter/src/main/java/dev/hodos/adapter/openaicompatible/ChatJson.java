package dev.hodos.adapter.openaicompatible;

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

final class ChatJson {

  private static final String CONTENT = "content";
  private static final String FUNCTION = "function";

  private final JsonMapper mapper = JsonMapper.builder().build();
  private final ToolJson tools = new ToolJson();

  String request(String model, Conversation conversation) {
    ObjectNode root = mapper.createObjectNode();
    root.put("model", model).put("max_tokens", ModelEndpoint.OUTPUT_TOKENS);
    ArrayNode messages = root.putArray("messages");
    messages.addObject().put("role", "system").put(CONTENT, conversation.system());
    conversation.messages().forEach(message -> message(message, messages.addObject()));
    if (!conversation.tools().isEmpty()) {
      ArrayNode offered = root.putArray("tools");
      conversation
          .tools()
          .forEach(tool -> {
            ObjectNode function = offered.addObject().put("type", FUNCTION).putObject(FUNCTION);
            function.put("name", tool.name()).put("description", tool.description());
            tools.schema(tool, function.putObject("parameters"));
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
    JsonNode message = root.path("choices").path(0).path("message");
    if (message.isMissingNode()) {
      throw endpoint.failed("answered no choice");
    }
    List<ToolCall> calls = new ArrayList<>();
    message.path("tool_calls").forEach(call -> calls.add(call(call, endpoint)));
    return new Turn(
        message.path(CONTENT).isString() ? message.path(CONTENT).asString() : "",
        calls,
        root.path("usage").path("prompt_tokens").asInt(0),
        root.path("usage").path("completion_tokens").asInt(0));
  }

  private ToolCall call(JsonNode call, ModelEndpoint endpoint) {
    String id = call.path("id").asString("");
    JsonNode arguments;
    try {
      arguments = mapper.readTree(call.path(FUNCTION).path("arguments").asString("{}"));
    } catch (JacksonException _) {
      arguments = mapper.missingNode();
    }
    if (!arguments.isObject()) {
      throw endpoint.failed("gave the tool call `" + id + "` arguments that are no JSON object");
    }
    return new ToolCall(
        id, call.path(FUNCTION).path("name").asString(""), tools.arguments(arguments));
  }

  private void message(Message message, ObjectNode into) {
    switch (message) {
      case Prompt prompt -> into.put("role", "user").put(CONTENT, prompt.text());
      case ToolResult result ->
          into.put("role", "tool").put("tool_call_id", result.call()).put(CONTENT, result.text());
      case null -> {}
      case Turn turn -> {
        into.put("role", "assistant").put(CONTENT, turn.text());
        if (!turn.calls().isEmpty()) {
          ArrayNode calls = into.putArray("tool_calls");
          turn.calls()
              .forEach(call ->
                  calls
                      .addObject()
                      .put("id", call.id())
                      .put("type", FUNCTION)
                      .putObject(FUNCTION)
                      .put("name", call.tool())
                      .put("arguments", mapper.writeValueAsString(call.arguments())));
        }
      }
    }
  }
}
