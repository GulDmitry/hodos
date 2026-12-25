package dev.hodos.harness.cli;

import dev.hodos.harness.verb.Terminal;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;

@Command(name = "hodos-loop")
final class RootCommand implements Callable<Integer> {

  private final Terminal terminal;

  RootCommand(Terminal terminal) {
    this.terminal = terminal;
  }

  @Override
  public Integer call() {
    return new HelpText(System.getenv()).usage(terminal);
  }
}
