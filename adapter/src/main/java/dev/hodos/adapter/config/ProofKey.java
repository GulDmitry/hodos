package dev.hodos.adapter.config;

import dev.hodos.core.config.Proving;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

record ProofKey(@Nullable List<String> command, @Nullable Integer timeLimit) {

  private static final int SECONDS = 600;

  Proving read(Path file) {
    return new Proving(
        Optional.ofNullable(command).orElse(List.of()),
        ConfigurationReader.budget(timeLimit, SECONDS, "proof.time-limit", file));
  }
}
