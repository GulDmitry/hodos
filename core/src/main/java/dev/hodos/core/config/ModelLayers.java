package dev.hodos.core.config;

import java.util.List;

public record ModelLayers(List<String> graphql, List<String> processes, List<String> scip) {

  public ModelLayers {
    graphql = List.copyOf(graphql);
    processes = List.copyOf(processes);
    scip = List.copyOf(scip);
  }
}
