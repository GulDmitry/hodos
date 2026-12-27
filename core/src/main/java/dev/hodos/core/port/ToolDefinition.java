package dev.hodos.core.port;

import java.util.List;

public record ToolDefinition(String name, String description, List<String> parameters) {

  public ToolDefinition {
    parameters = List.copyOf(parameters);
  }
}
