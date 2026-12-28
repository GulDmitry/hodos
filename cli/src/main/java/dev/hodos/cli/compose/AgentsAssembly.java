package dev.hodos.cli.compose;

import dev.hodos.adapter.agnix.AgnixLint;
import dev.hodos.adapter.process.Program;
import dev.hodos.check.AgentsGate;
import dev.hodos.core.config.AgentFiles;
import dev.hodos.core.gate.Gate;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

public final class AgentsAssembly {

  private static final String LINTER = "agnix";
  private static final Duration LIMIT = Duration.ofSeconds(60);

  private AgentsAssembly() {}

  // The program's name is fixed here, never read from the checked tree.
  public static Gate gate(Path root, AgentFiles agents, List<Path> programs) {
    return new AgentsGate(
        new AgnixLint(root, agents.report().map(Path::of), new Program(LINTER, programs, LIMIT)),
        agents.version());
  }
}
