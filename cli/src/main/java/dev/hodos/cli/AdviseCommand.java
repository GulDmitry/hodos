package dev.hodos.cli;

import dev.hodos.adapter.json.AdviceJson;
import dev.hodos.adapter.profile.ProfileReader;
import dev.hodos.advise.Advice;
import dev.hodos.advise.FlattenIndexRecommender;
import dev.hodos.advise.SplitNodeRecommender;
import dev.hodos.check.Exemptions;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.model.Finding;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.profile.ProfileException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Spec;

@Command(
    name = "advise",
    description =
        "Prints the restructurings that would clear the most findings of a tree; edits nothing.",
    mixinStandardHelpOptions = true)
final class AdviseCommand implements Callable<Integer> {

  @Mixin private final CheckOptions options = new CheckOptions();

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    Path root = options.root();
    if (!Files.isDirectory(root)) {
      throw new ParameterException(spec.commandLine(), "No directory to read: " + root);
    }
    try {
      print(advise(root));
      return 0;
    } catch (ConfigurationException | ProfileException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
  }

  // Frozen findings are kept: a baseline is debt, and advice on clearing it is what it lacks.
  private List<Recommendation> advise(Path root) {
    ConfigurationAssembly assembly = new ConfigurationAssembly();
    Configuration configuration = assembly.configuration(root);
    ProfileReader reader = assembly.reader(root, configuration);
    SpecTree tree =
        assembly.coded(
            root,
            configuration,
            assembly.tree(root, reader),
            assembly.symbols(root, configuration));
    List<GateResult> results =
        assembly.gates(root, configuration, reader).select(Set.of()).stream()
            .map((Gate gate) -> gate.run(tree))
            .toList();
    results.stream()
        .flatMap(result -> result.notices().stream())
        .distinct()
        .forEach(spec.commandLine().getErr()::println);
    List<Finding> findings =
        results.stream().flatMap(result -> result.findings().stream()).toList();
    Exemptions exemptions = new Exemptions(configuration.exempt());
    return new Advice(
            List.of(
                new SplitNodeRecommender(exemptions::exempt),
                new FlattenIndexRecommender(configuration.reach().index(), exemptions::exempt)))
        .recommend(tree, exemptions.keep(findings));
  }

  private void print(List<Recommendation> recommendations) {
    spec.commandLine()
        .getOut()
        .printf(
            "%s",
            options.format() == ReportFormat.JSON
                ? new AdviceJson().write(recommendations)
                : Advice.text(recommendations));
  }
}
