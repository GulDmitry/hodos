package dev.hodos.core.config;

import java.util.List;

public record Layers(
    SourceCode code,
    ContractLayers contracts,
    ModelLayers models,
    CopyLayers copy,
    List<String> rules) {

  public Layers {
    rules = List.copyOf(rules);
  }
}
