package dev.hodos.loop;

import dev.hodos.loop.cli.LoopCommand;
import dev.hodos.loop.host.BacklogBoard;
import dev.hodos.loop.host.ClaudeAgent;
import dev.hodos.loop.host.CodexbarUsage;
import dev.hodos.loop.host.GitRepo;
import dev.hodos.loop.host.HostMachine;
import dev.hodos.loop.host.HostPrograms;
import dev.hodos.loop.host.SleepPause;
import dev.hodos.loop.port.Ports;
import dev.hodos.loop.verb.Terminal;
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
            new PrintWriter(System.err, true, StandardCharsets.UTF_8));
    System.exit(new LoopCommand(repository, ports, terminal).execute(args));
  }
}
