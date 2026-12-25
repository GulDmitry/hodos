package dev.hodos.cli;

import dev.hodos.adapter.agnix.AgnixLint;
import dev.hodos.adapter.process.Program;
import dev.hodos.check.AgentsGate;
import dev.hodos.core.config.AgentFiles;
import dev.hodos.core.gate.Gate;
import java.io.File;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Arrays;
import java.util.Optional;

final class AgentsAssembly {

  private static final String LINTER = "agnix";
  private static final Duration LIMIT = Duration.ofSeconds(60);

  private AgentsAssembly() {}

  // The program's name is fixed here, never read from the checked tree.
  static Gate gate(Path root, AgentFiles agents) {
    return new AgentsGate(
        new AgnixLint(
            root,
            agents.report().map(Path::of),
            new Program(
                LINTER,
                Arrays.stream(
                        Optional.ofNullable(System.getenv("PATH"))
                            .orElse("")
                            .split(File.pathSeparator))
                    .filter(folder -> !folder.isEmpty())
                    .map(Path::of)
                    .toList(),
                LIMIT)),
        agents.version());
  }
}
