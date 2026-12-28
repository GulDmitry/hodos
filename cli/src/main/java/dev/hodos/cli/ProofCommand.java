package dev.hodos.cli;

import dev.hodos.adapter.http.JdkHttp;
import dev.hodos.adapter.json.MutantFile;
import dev.hodos.adapter.model.ModelDrivers;
import dev.hodos.adapter.process.CommandTestRun;
import dev.hodos.cli.compose.CacheAssembly;
import dev.hodos.cli.compose.ConfigurationAssembly;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.Navigation;
import dev.hodos.core.config.Proving;
import dev.hodos.core.finding.Mutant;
import dev.hodos.core.port.Model;
import dev.hodos.core.port.ModelException;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.profile.ProfileException;
import dev.hodos.proof.Proof;
import dev.hodos.proof.ProofException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

@Command(
    name = "proof",
    description =
        "Writes a code mutant per scenario through the configured model, runs the configured tests"
            + " on a copy of the tree, and says whether each scenario is pinned; advisory.",
    mixinStandardHelpOptions = true,
    subcommands = ProofAcceptCommand.class)
final class ProofCommand implements Callable<Integer> {

  static final String LAST = ".hodos/proof/mutants.json";
  static final String ACCEPTED = "hodos-proof/mutants.json";

  @Parameters(
      index = "0",
      defaultValue = ".",
      paramLabel = "<directory>",
      description = "The tree to read; the working directory when left out.")
  private Path root = Path.of(".");

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    try {
      ConfigurationAssembly assembly = new ConfigurationAssembly();
      Configuration configuration = assembly.configuration(root);
      SpecTree tree =
          assembly.coded(
              root,
              configuration,
              assembly.tree(root, assembly.reader(root, configuration)),
              assembly.symbols(root, configuration, CacheAssembly.off().declaredTypes()));
      Navigation nav = configuration.nav();
      Proving proving = nav.advisory().proof();
      Model absent =
          (_, _) -> {
            throw new ConfigurationException(
                "`hodos proof` needs a model for a scenario no stored mutant covers, and hodos.yml"
                    + " names none under the key `model`");
          };
      Proof.Result result =
          new Proof(
                  new ModelDrivers(System.getenv(), new JdkHttp(), HodosCommand.clockOf(spec))
                      .model(nav)
                      .orElse(absent),
                  new CommandTestRun(
                      root, proving.command(), Duration.ofSeconds(proving.seconds())),
                  Duration.ofSeconds(nav.limits().seconds()))
              .run(tree, new MutantFile(root.resolve(ACCEPTED)).read());
      new MutantFile(root.resolve(LAST))
          .write(result.judged().stream().map(Proof.Judged::mutant).toList());
      result.judged().forEach(judged -> spec.commandLine().getOut().print(printed(judged)));
      spec.commandLine()
          .getOut()
          .printf(
              "%d scenarios planned: their requirements name no code anchor%n", result.planned());
      return 0;
    } catch (ConfigurationException | ProfileException | ModelException | ProofException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
  }

  private static String printed(Proof.Judged judged) {
    Mutant mutant = judged.mutant();
    return "%s `%s` (%s:%d): %s%s%n%s"
        .formatted(
            judged.verdict().label(),
            mutant.scenario(),
            judged.scenario().span().file(),
            judged.scenario().span().firstLine(),
            judged.why(),
            judged.failed().stream()
                .map(test -> " `" + test + "`")
                .collect(Collectors.joining(",")),
            mutant.diff().lines().map(line -> "    " + line + "\n").collect(Collectors.joining()));
  }
}
