package dev.hodos.cli;

import dev.hodos.adapter.json.MutantFile;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.finding.Mutant;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.function.Function;
import java.util.stream.Collectors;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

@Command(
    name = "accept",
    description =
        "Stores the last run's mutant of a scenario under hodos-proof/, replayed while the"
            + " scenario's text is unchanged.",
    mixinStandardHelpOptions = true)
final class ProofAcceptCommand implements Callable<Integer> {

  @Parameters(index = "0", paramLabel = "<scenario>", description = "The scenario's id.")
  private String scenario = "";

  @Parameters(
      index = "1",
      defaultValue = ".",
      paramLabel = "<directory>",
      description = "The tree to read; the working directory when left out.")
  private Path root = Path.of(".");

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    try {
      Mutant accepted =
          new MutantFile(root.resolve(ProofCommand.LAST))
              .read().stream()
                  .filter(mutant -> mutant.scenario().equals(scenario))
                  .findFirst()
                  .orElseThrow(() ->
                      new ConfigurationException(
                          "`" + scenario + "` names no scenario of the last `hodos proof` run"));
      MutantFile stored = new MutantFile(root.resolve(ProofCommand.ACCEPTED));
      Map<String, Mutant> kept =
          stored.read().stream()
              .collect(Collectors.toMap(Mutant::scenario, Function.identity(), (one, _) -> one));
      kept.put(scenario, accepted);
      stored.write(List.copyOf(kept.values()));
      spec.commandLine()
          .getOut()
          .printf("accepted `%s` into %s%n", scenario, ProofCommand.ACCEPTED);
      return 0;
    } catch (ConfigurationException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
  }
}
