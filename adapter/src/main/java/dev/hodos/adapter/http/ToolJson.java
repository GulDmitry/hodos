package dev.hodos.adapter.http;

import dev.hodos.core.port.ToolDefinition;
import java.util.Map;
import java.util.TreeMap;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;

public final class ToolJson {

  public void schema(ToolDefinition tool, ObjectNode into) {
    into.put("type", "object");
    ObjectNode properties = into.putObject("properties");
    tool.parameters().forEach(parameter -> properties.putObject(parameter).put("type", "string"));
  }

  public Map<String, String> arguments(JsonNode object) {
    Map<String, String> arguments = new TreeMap<>();
    object
        .properties()
        .forEach(entry ->
            arguments.put(
                entry.getKey(),
                entry.getValue().isString()
                    ? entry.getValue().asString()
                    : entry.getValue().toString()));
    return arguments;
  }
}
