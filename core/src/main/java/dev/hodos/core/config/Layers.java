package dev.hodos.core.config;

import java.util.List;

public record Layers(SourceCode code, List<String> openapi, List<String> rules) {

  public Layers {
    openapi = List.copyOf(openapi);
    rules = List.copyOf(rules);
  }
}
