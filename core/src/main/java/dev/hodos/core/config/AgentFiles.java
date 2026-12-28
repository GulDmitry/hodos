package dev.hodos.core.config;

import java.util.Optional;

public record AgentFiles(Optional<String> version, Optional<String> report) {

  public static AgentFiles defaults() {
    return new AgentFiles(Optional.empty(), Optional.empty());
  }
}
