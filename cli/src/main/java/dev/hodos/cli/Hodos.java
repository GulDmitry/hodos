package dev.hodos.cli;

import java.util.Objects;
import picocli.CommandLine;

public final class Hodos {

  private Hodos() {}

  public static void main(String[] args) {
    System.exit(commandLine().execute(args));
  }

  static CommandLine commandLine() {
    CommandLine hodos = new CommandLine(new HodosCommand());
    CommandLine check = Objects.requireNonNull(hodos.getSubcommands().get("check"));
    Gates.descriptions()
        .forEach((id, description) -> {
          CommandLine gate = new CommandLine(new GateCommand(id));
          gate.getCommandSpec().usageMessage().description(description);
          check.addSubcommand(id, gate);
        });
    return hodos.setCaseInsensitiveEnumValuesAllowed(true);
  }
}
