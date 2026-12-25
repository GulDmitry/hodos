package dev.hodos.harness.cli;

import dev.hodos.harness.verb.Terminal;
import java.util.Objects;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;

@Command(
    name = "version",
    aliases = {"--version"})
final class VersionCommand implements Callable<Integer> {

  private final Terminal terminal;

  VersionCommand(Terminal terminal) {
    this.terminal = terminal;
  }

  @Override
  public Integer call() {
    String version =
        Objects.requireNonNullElse(
            VersionCommand.class.getPackage().getImplementationVersion(), "unknown");
    terminal.out().println("hodos-loop " + version);
    terminal.out().flush();
    return 0;
  }
}
