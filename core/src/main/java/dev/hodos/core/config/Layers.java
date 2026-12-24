package dev.hodos.core.config;

import java.util.List;

public record Layers(
    SourceCode code,
    List<String> openapi,
    List<String> migrations,
    List<String> entities,
    List<String> asyncapi,
    List<String> proto,
    CopyLayers copy,
    List<String> rules) {

  public Layers {
    openapi = List.copyOf(openapi);
    migrations = List.copyOf(migrations);
    entities = List.copyOf(entities);
    asyncapi = List.copyOf(asyncapi);
    proto = List.copyOf(proto);
    rules = List.copyOf(rules);
  }
}
