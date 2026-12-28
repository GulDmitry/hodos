package dev.hodos.cli;

import dev.hodos.cli.compose.Gates;
import dev.hodos.cli.compose.Progress;
import dev.hodos.core.index.IndexShape;
import dev.hodos.core.index.Verb;
import dev.hodos.core.nav.Arm;
import java.time.InstantSource;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import picocli.CommandLine;
import picocli.CommandLine.ITypeConverter;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Model.OptionSpec;
import picocli.CommandLine.RunLast;
import picocli.CommandLine.TypeConversionException;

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
    CommandLine hodos = new CommandLine(new HodosCommand(clock, environment));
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
    hodos.registerConverter(IndexShape.class, byLabel(IndexShape.class, IndexShape::label));
    hodos.registerConverter(Arm.class, byLabel(Arm.class, Arm::label));
    HelpGroups.install(hodos);
    singleVersionOption(hodos);
    HodosCommand command = hodos.getCommand();
    hodos.setExecutionStrategy(parsed -> {
      hodos.setColorScheme(ColourPolicy.of(environment, command.color()).scheme());
      command.hosting().progress(new Progress(hodos.getErr(), clock, terminal));
      return new RunLast().execute(parsed);
    });
    return hodos
        .setParameterExceptionHandler(new UsageErrors())
        .setCaseInsensitiveEnumValuesAllowed(true);
  }

  private static <E extends Enum<E>> ITypeConverter<E> byLabel(
      Class<E> type, Function<E, String> label) {
    return value ->
        Arrays.stream(type.getEnumConstants())
            .filter(each -> label.apply(each).equalsIgnoreCase(value))
            .findFirst()
            .orElseThrow(() ->
                new TypeConversionException(
                    "expected one of "
                        + Arrays.stream(type.getEnumConstants()).map(label).toList()
                        + " but was '"
                        + value
                        + "'"));
  }

  private static boolean terminal() {
    return StandardErrorProbe.isTerminal();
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
