package dev.hodos.harness.host;

import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.port.Program;
import dev.hodos.harness.port.Programs;
import dev.hodos.harness.port.Usage;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class CodexbarUsage implements Usage {

  private static final Duration LIMIT = Duration.ofSeconds(60);

  private final Programs programs;
  private final Path repository;

  public CodexbarUsage(Programs programs, Path repository) {
    this.programs = programs;
    this.repository = repository;
  }

  @Override
  public Optional<String> report() {
    Outcome outcome =
        programs.run(
            new Program(
                List.of("codexbar", "usage", "--provider", "claude", "--json", "--no-color"),
                repository,
                Map.of(),
                "",
                LIMIT));
    return Optional.of(outcome.output())
        .filter(output -> outcome.exit() == 0 && !outcome.stopped());
  }
}
