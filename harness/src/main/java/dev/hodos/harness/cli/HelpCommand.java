package dev.hodos.harness.cli;

import dev.hodos.harness.verb.Terminal;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;

@Command(
    name = "help",
    aliases = {"-h", "--help"})
final class HelpCommand implements Callable<Integer> {

  private final Terminal terminal;

  HelpCommand(Terminal terminal) {
    this.terminal = terminal;
  }

  @Override
  public Integer call() {
    terminal.out().print(new HelpText(System.getenv()).text(terminal.ansi()));
    terminal.out().flush();
    return 0;
  }
}
