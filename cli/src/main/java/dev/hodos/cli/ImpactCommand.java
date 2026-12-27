package dev.hodos.cli;

import dev.hodos.adapter.filesystem.GitRevisions;
import dev.hodos.adapter.filesystem.RevisionException;
import dev.hodos.adapter.json.ChangesJson;
import dev.hodos.cli.compose.CacheAssembly;
import dev.hodos.cli.compose.RevisionAssembly;
import dev.hodos.core.change.Impact;
import dev.hodos.core.change.Impacted;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.profile.ProfileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

@Command(
    name = "impact",
    description =
        "Lists the requirements, capabilities and pages that touched files or symbols reach, each"
            + " with its reason.",
    mixinStandardHelpOptions = true)
final class ImpactCommand implements Callable<Integer> {

  @Parameters(
      arity = "0..*",
      paramLabel = "<path or symbol>",
      description = "A touched path, relative to the tree, or a code symbol.")
  private List<String> touched = new ArrayList<>();

  @Option(
      names = "--since",
      paramLabel = "<revision>",
      description = "Adds every path differing between that revision and the working tree.")
  private @Nullable String since;

  @Option(names = "--tree", paramLabel = "<directory>", description = "The tree read. Default `.`.")
  private Path root = Path.of(".");

  @Option(
      names = "--format",
      defaultValue = "human",
      paramLabel = "<format>",
      description = "human: one node per line with its reason; json: one JSON document.")
  private ReportFormat format = ReportFormat.HUMAN;

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    ReportFormat chosen = format.withoutFindings(spec.commandLine());
    try {
      List<String> all = new ArrayList<>(touched);
      if (since != null) {
        all.addAll(new GitRevisions(root).touched(since));
      }
      if (all.isEmpty()) {
        throw new ParameterException(
            spec.commandLine(), "name a touched path or symbol, or a revision with `--since`");
      }
      List<Impacted> impacted =
          new Impact()
              .of(
                  new RevisionAssembly().revision(root, CacheAssembly.off().declaredTypes()).tree(),
                  all);
      StringBuilder human = new StringBuilder();
      impacted.forEach(
          each -> human.append(each.id().value()).append(": ").append(each.reason()).append('\n'));
      spec.commandLine()
          .getOut()
          .print(chosen == ReportFormat.JSON ? new ChangesJson().impact(impacted) : human);
      spec.commandLine().getOut().flush();
      return 0;
    } catch (RevisionException | ConfigurationException | ProfileException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
  }
}
