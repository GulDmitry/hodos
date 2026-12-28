package dev.hodos.harness.cli;

import dev.hodos.harness.agent.AgentRegistry;
import dev.hodos.harness.budget.WeeklyBudget;
import dev.hodos.harness.config.LoopConfig;
import dev.hodos.harness.gate.WorktreeEndGate;
import dev.hodos.harness.launch.LaunchRoom;
import dev.hodos.harness.port.Ports;
import dev.hodos.harness.process.RunningBuilds;
import dev.hodos.harness.run.LoopLog;
import dev.hodos.harness.session.LoopSessionLoad;
import dev.hodos.harness.state.StateDir;
import dev.hodos.harness.verb.Context;
import dev.hodos.harness.verb.Loop;
import dev.hodos.harness.verb.Terminal;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.regex.Pattern;

public final class LoopCommand {

  private static final String SETTINGS = "harness/loop.properties";
  private static final Pattern MODES = Pattern.compile("todo|support");

  private final Path repository;
  private final Ports ports;
  private final Terminal terminal;

  public LoopCommand(Path repository, Ports ports, Terminal terminal) {
    this.repository = repository;
    this.ports = ports;
    this.terminal = terminal;
  }

  public int execute(String... arguments) {
    Map<String, String> properties = settings();
    Optional<String> missing = LoopConfig.missingKey(properties);
    if (missing.isPresent()) {
      terminal.err().println("hodos-loop: " + SETTINGS + " lacks the key " + missing.get());
      terminal.err().flush();
      return 2;
    }
    StateDir state = StateDir.open(repository);
    Context context =
        new Context(
            repository, ports, state, LoopConfig.of(properties), terminal(state, arguments));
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

  // A mode's standard error is kept in loop.log; a verb's is not, being a session's tool call.
  private Terminal terminal(StateDir state, String... arguments) {
    if (arguments.length == 0 || !MODES.matcher(arguments[0]).matches()) {
      return terminal;
    }
    return new Terminal(
        terminal.out(),
        new PrintWriter(new LoopLog(terminal.err(), state.file("loop.log"), ports.clock()), true),
        terminal.ansi());
  }

  private Map<String, String> settings() {
    var properties = new Properties();
    Path file = repository.resolve(SETTINGS);
    if (Files.isRegularFile(file)) {
      try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
        properties.load(reader);
      } catch (IOException e) {
        throw new UncheckedIOException("Cannot read " + file, e);
      }
    }
    Map<String, String> settings = new HashMap<>();
    properties.stringPropertyNames().forEach(key -> settings.put(key, properties.getProperty(key)));
    return settings;
  }
}
