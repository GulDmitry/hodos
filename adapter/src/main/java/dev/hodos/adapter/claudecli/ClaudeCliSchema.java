package dev.hodos.adapter.claudecli;

import dev.hodos.core.port.Conversation;
import dev.hodos.core.port.ToolDefinition;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

final class ClaudeCliSchema {

  private static final String TOOL = "tool";
  private static final String TEXT = "text";
  private static final String TYPE = "type";
  private static final String STRING = "string";
  private static final String DESCRIPTION = "description";

  private final JsonMapper mapper = JsonMapper.builder().build();

  String of(Conversation conversation) {
    ObjectNode root = mapper.createObjectNode().put(TYPE, "object");
    ObjectNode properties = root.putObject("properties");
    List<ToolDefinition> tools = conversation.tools();
    if (tools.isEmpty()) {
      properties.putObject(TEXT).put(TYPE, STRING);
      root.putArray("required").add(TEXT);
    } else {
      properties.putObject(TOOL).put(TYPE, STRING).put(DESCRIPTION, names(tools, _ -> true));
      tools.stream()
          .flatMap(tool -> tool.parameters().stream())
          .distinct()
          .forEach(parameter -> parameter(properties.putObject(parameter), parameter, tools));
      root.putArray("required").add(TOOL);
    }
    root.put("additionalProperties", false);
    return mapper.writeValueAsString(root);
  }

  private static void parameter(ObjectNode property, String parameter, List<ToolDefinition> tools) {
    if (tools.stream().anyMatch(tool -> tool.lists().contains(parameter))) {
      property.put(TYPE, "array").putObject("items").put(TYPE, STRING);
    } else {
      property.put(TYPE, STRING);
    }
    property.put(DESCRIPTION, names(tools, tool -> tool.parameters().contains(parameter)));
  }

  private static String names(List<ToolDefinition> tools, Predicate<ToolDefinition> taking) {
    return tools.stream()
        .filter(taking)
        .map(ToolDefinition::name)
        .collect(Collectors.joining(", ", "of ", ""));
  }
}
