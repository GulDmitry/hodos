package dev.hodos.core.port;

import java.util.List;

public record ToolDefinition(
    String name, String description, List<String> parameters, List<String> lists) {

  public ToolDefinition {
    parameters = List.copyOf(parameters);
    lists = List.copyOf(lists);
  }

  public ToolDefinition(String name, String description, List<String> parameters) {
    this(name, description, parameters, List.of());
  }
}
