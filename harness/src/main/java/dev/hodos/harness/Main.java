package dev.hodos.harness;

import dev.hodos.harness.cli.Colour;
import dev.hodos.harness.cli.LoopCommand;
import dev.hodos.harness.host.BacklogBoard;
import dev.hodos.harness.host.ClaudeAgent;
import dev.hodos.harness.host.CodexbarUsage;
import dev.hodos.harness.host.GitRepo;
import dev.hodos.harness.host.HostMachine;
import dev.hodos.harness.host.HostPrograms;
import dev.hodos.harness.host.SleepPause;
import dev.hodos.harness.port.Ports;
import dev.hodos.harness.verb.Terminal;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.InstantSource;

public final class Main {

  private Main() {}

  // The launcher passes the repository it sits in; Claude Code keeps its transcripts under the
  // user's home.
  public static void main(String[] args) {
    Path repository =
        Path.of(System.getProperty("hodos.loop.repository", ".")).toAbsolutePath().normalize();
    Path projects = Path.of(System.getProperty("user.home"), ".claude", "projects");
    HostPrograms programs = new HostPrograms();
    Ports ports =
        new Ports(
            programs,
            new ClaudeAgent(programs, repository, projects),
            new GitRepo(programs, repository),
            new BacklogBoard(programs, repository),
            new CodexbarUsage(programs, repository),
            new HostMachine(programs, repository),
            new SleepPause(),
            InstantSource.system());
    Terminal terminal =
        new Terminal(
            new PrintWriter(System.out, true, StandardCharsets.UTF_8),
            new PrintWriter(System.err, true, StandardCharsets.UTF_8),
            Colour.of(System.getenv()));
    System.exit(new LoopCommand(repository, ports, terminal).execute(args));
  }
}
