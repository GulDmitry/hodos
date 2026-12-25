package dev.hodos.loop.cli;

import dev.hodos.loop.run.Invocation;
import dev.hodos.loop.run.Sessions;
import dev.hodos.loop.verb.Terminal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

@Command
final class ModeCommand implements Callable<Integer> {

  private final String mode;
  private final Sessions sessions;
  private final Terminal terminal;

  @Parameters private List<String> arguments = new ArrayList<>();

  @Option(names = {"-i", "--interactive"})
  private boolean interactive;

  ModeCommand(String mode, Sessions sessions, Terminal terminal) {
    this.mode = mode;
    this.sessions = sessions;
    this.terminal = terminal;
  }

  @Override
  public Integer call() {
    if (interactive) {
      return terminal.notBuilt("-i");
    }
    List<String> call = new ArrayList<>(List.of(mode));
    call.addAll(arguments);
    return Invocation.parse(call)
        .map(sessions::run)
        .orElseGet(() -> new HelpText().usage(terminal));
  }
}
