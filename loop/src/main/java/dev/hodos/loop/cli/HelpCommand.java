package dev.hodos.loop.cli;

import dev.hodos.loop.verb.Terminal;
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
    terminal.out().print(new HelpText().text());
    terminal.out().flush();
    return 0;
  }
}
