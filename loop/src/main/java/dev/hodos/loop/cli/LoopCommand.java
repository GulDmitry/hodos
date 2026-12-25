package dev.hodos.loop.cli;

import dev.hodos.loop.agent.AgentRegistry;
import dev.hodos.loop.budget.WeeklyBudget;
import dev.hodos.loop.config.LoopConfig;
import dev.hodos.loop.gate.WorktreeEndGate;
import dev.hodos.loop.launch.LaunchRoom;
import dev.hodos.loop.port.Ports;
import dev.hodos.loop.process.RunningBuilds;
import dev.hodos.loop.session.LoopSessionLoad;
import dev.hodos.loop.state.StateDir;
import dev.hodos.loop.verb.Context;
import dev.hodos.loop.verb.Loop;
import dev.hodos.loop.verb.Terminal;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Properties;

public final class LoopCommand {

  private static final String SETTINGS = "loop/loop.properties";

  private final Path repository;
  private final Ports ports;
  private final Terminal terminal;

  public LoopCommand(Path repository, Ports ports, Terminal terminal) {
    this.repository = repository;
    this.ports = ports;
    this.terminal = terminal;
  }

  public int execute(String... arguments) {
    Properties properties = settings();
    Optional<String> missing = LoopConfig.missingKey(properties);
    if (missing.isPresent()) {
      terminal.err().println("hodos-loop: " + SETTINGS + " lacks the key " + missing.get());
      terminal.err().flush();
      return 2;
    }
    Context context =
        new Context(
            repository, ports, StateDir.open(repository), LoopConfig.of(properties), terminal);
    WeeklyBudget budget = new WeeklyBudget(context);
    AgentRegistry agents = new AgentRegistry(context);
    Loop loop =
        new Loop(
            context,
            budget,
            new RunningBuilds(context, agents),
            agents,
            new WorktreeEndGate(context, budget),
            new LaunchRoom(context),
            new LoopSessionLoad(context));
    return new Verbs(loop).commandLine().execute(arguments);
  }

  private Properties settings() {
    Properties properties = new Properties();
    Path file = repository.resolve(SETTINGS);
    if (Files.isRegularFile(file)) {
      try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
        properties.load(reader);
      } catch (IOException e) {
        throw new UncheckedIOException("Cannot read " + file, e);
      }
    }
    return properties;
  }
}
