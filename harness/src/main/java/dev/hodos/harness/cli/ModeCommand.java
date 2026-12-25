package dev.hodos.harness.cli;

import dev.hodos.harness.run.Invocation;
import dev.hodos.harness.run.Sessions;
import dev.hodos.harness.verb.Terminal;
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

  @Parameters(completionCandidates = Words.class)
  private List<String> arguments = new ArrayList<>();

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
        .orElseGet(() -> new HelpText(System.getenv()).usage(terminal));
  }

  static final class Words extends ArrayList<String> {
    private static final long serialVersionUID = 1L;

    Words() {
      super(List.of("balanced", "turbo", "reset", "refused"));
    }
  }
}
