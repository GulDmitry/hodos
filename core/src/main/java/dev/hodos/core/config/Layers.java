package dev.hodos.core.config;

import java.util.List;

public record Layers(
    SourceCode code,
    List<String> openapi,
    List<String> migrations,
    List<String> entities,
    List<String> rules) {

  public Layers {
    openapi = List.copyOf(openapi);
    migrations = List.copyOf(migrations);
    entities = List.copyOf(entities);
    rules = List.copyOf(rules);
  }
}
