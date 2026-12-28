package dev.hodos.adapter.agnix;

import dev.hodos.adapter.process.Program;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.port.AgentLint;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public final class AgnixLint implements AgentLint {

  private static final int ERRORS_FOUND = 1;

  private final List<String> arguments =
      List.of("--format", "json", "--locale", "en", "--ignore-inline-suppressions", ".");
  private final AgnixReport report = new AgnixReport();
  private final Path root;
  private final Optional<Path> recorded;
  private final Program program;

  public AgnixLint(Path root, Optional<Path> recorded, Program program) {
    this.root = root;
    this.recorded = recorded;
    this.program = program;
  }

  @Override
  public Answer run() {
    return recorded
        .map(root::resolve)
        .map(this::recorded)
        .orElseGet(() ->
            program
                .run(root, arguments)
                .map(run -> run.stopped() ? stopped() : ran(run))
                .orElseGet(() -> new Answer(AgnixReport.LINTER, Optional.empty(), List.of())));
  }

  private Answer recorded(Path file) {
    try {
      return report.read(Files.readString(file));
    } catch (NoSuchFileException e) {
      throw new ConfigurationException(file + ": no recorded agnix report", e);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  private static Answer stopped() {
    return new Answer(AgnixReport.LINTER, Optional.empty(), List.of(), true);
  }

  private Answer ran(Program.Run run) {
    if (run.exit() > ERRORS_FOUND) {
      throw new ConfigurationException(
          AgnixReport.LINTER
              + " exited "
              + run.exit()
              + ": "
              + run.error().lines().findFirst().orElse(""));
    }
    if (run.exit() == ERRORS_FOUND && run.output().isBlank() && !run.error().isBlank()) {
      return new Answer(
          AgnixReport.LINTER,
          Optional.empty(),
          List.of(),
          false,
          Optional.of(run.error().lines().findFirst().orElse("")));
    }
    return report.read(run.output());
  }
}
