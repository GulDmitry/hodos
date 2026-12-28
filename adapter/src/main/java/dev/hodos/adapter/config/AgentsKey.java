package dev.hodos.adapter.config;

import dev.hodos.core.config.AgentFiles;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

record AgentsKey(@Nullable String version, @Nullable String report) {

  AgentFiles read() {
    return new AgentFiles(Optional.ofNullable(version), Optional.ofNullable(report));
  }
}
