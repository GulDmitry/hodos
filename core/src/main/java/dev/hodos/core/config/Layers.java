package dev.hodos.core.config;

import java.util.List;

public record Layers(SourceCode code, List<String> openapi) {

  public Layers {
    openapi = List.copyOf(openapi);
  }
}
