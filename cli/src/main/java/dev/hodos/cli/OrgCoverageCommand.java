package dev.hodos.cli;

import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.adapter.nav.OrgGold;
import dev.hodos.cli.compose.CacheAssembly;
import dev.hodos.cli.compose.ConfigurationAssembly;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.profile.ProfileException;
import dev.hodos.nav.OrgCoverage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

@Command(
    name = "coverage",
    description =
        "Scores how much of a hand-labelled written specification the generated facts cover.",
    mixinStandardHelpOptions = true)
final class OrgCoverageCommand implements Callable<Integer> {

  private static final String SPEC = "spec";

  @Parameters(
      index = "0",
      paramLabel = "<gold>",
      description = "The TSV with the columns `id`, `class` and `facts`.")
  private Path gold;

  @Option(
      names = "--tree",
      paramLabel = "<directory>",
      description = "The tree whose facts are read. Default `.`.")
  private Path root = Path.of(".");

  @Option(names = "--private", description = "Print totals only, no row id.")
  private boolean totalsOnly;

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    if (!Files.isDirectory(root)) {
      throw new ParameterException(spec.commandLine(), "No directory to read: " + root);
    }
    try {
      ConfigurationAssembly assembly = new ConfigurationAssembly();
      Configuration configuration = assembly.configuration(root);
      DirectoryTree files = assembly.tree(root, assembly.reader(root, configuration));
      SpecTree tree =
          assembly.coded(
              root,
              configuration,
              files,
              assembly.symbols(root, configuration, CacheAssembly.off().declaredTypes()));
      Set<String> facts =
          tree.graph().nodes().stream()
              .filter(OrgCoverageCommand::generated)
              .map(node -> node.id().value())
              .collect(Collectors.toSet());
      OrgCoverage coverage = new OrgCoverage(new OrgGold().read(gold), facts);
      spec.commandLine().getOut().printf("%s", totalsOnly ? coverage.totals() : coverage.text());
      return 0;
    } catch (ConfigurationException | ProfileException | CaseException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
  }

  private static boolean generated(Node node) {
    return !SPEC.equals(node.layer())
        && node.kind() != NodeKind.DOCUMENT
        && node.kind() != NodeKind.SECTION;
  }
}
