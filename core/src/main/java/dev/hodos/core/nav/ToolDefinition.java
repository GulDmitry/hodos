package dev.hodos.core.nav;

import java.util.List;

public record ToolDefinition(String name, String description, List<String> parameters) {

  public ToolDefinition {
    parameters = List.copyOf(parameters);
  }
}
