package dev.hodos.cli;

import dev.hodos.core.index.Verb;
import java.util.Arrays;
import java.util.Map;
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
    Arrays.stream(Verb.values())
        .map(verb ->
            Map.entry(
                verb,
                Objects.requireNonNull(hodos.getSubcommands().get(verb.label())).getCommandSpec()))
        .filter(command -> command.getValue().usageMessage().description().length == 0)
        .forEach(command ->
            command.getValue().usageMessage().description(command.getKey().description()));
    return hodos.setCaseInsensitiveEnumValuesAllowed(true);
  }
}
