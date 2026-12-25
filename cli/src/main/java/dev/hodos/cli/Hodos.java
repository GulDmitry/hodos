package dev.hodos.cli;

import dev.hodos.core.index.Verb;
import java.io.Console;
import java.time.InstantSource;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import picocli.CommandLine;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Model.OptionSpec;
import picocli.CommandLine.RunLast;

public final class Hodos {

  private Hodos() {}

  public static void main(String[] args) {
    System.exit(commandLine().execute(args));
  }

  static CommandLine commandLine() {
    return commandLine(System.getenv(), terminal(), InstantSource.system());
  }

  static CommandLine commandLine(
      Map<String, String> environment, boolean terminal, InstantSource clock) {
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
    HelpGroups.install(hodos);
    singleVersionOption(hodos);
    HodosCommand command = hodos.getCommand();
    hodos.setExecutionStrategy(parsed -> {
      hodos.setColorScheme(ColourPolicy.of(environment, command.color()).scheme());
      command.progress(new Progress(hodos.getErr(), clock, terminal));
      return new RunLast().execute(parsed);
    });
    return hodos
        .setParameterExceptionHandler(new UsageErrors())
        .setCaseInsensitiveEnumValuesAllowed(true);
  }

  private static boolean terminal() {
    return Optional.ofNullable(System.console()).map(Console::isTerminal).orElse(false);
  }

  private static void singleVersionOption(CommandLine hodos) {
    hodos.getSubcommands().entrySet().stream()
        .filter(entry -> !"help".equals(entry.getKey()))
        .forEach(entry -> withoutVersionOption(entry.getValue()));
  }

  private static void withoutVersionOption(CommandLine command) {
    CommandSpec spec = command.getCommandSpec();
    spec.usageMessage().autoWidth(true).sortOptions(false);
    spec.mixinStandardHelpOptions(false);
    spec.addOption(
        OptionSpec.builder("-h", "--help")
            .usageHelp(true)
            .description("Show this help message and exit.")
            .build());
    command.getSubcommands().values().forEach(Hodos::withoutVersionOption);
  }
}
