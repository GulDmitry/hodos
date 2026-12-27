package dev.hodos.cli;

import dev.hodos.adapter.filesystem.GitRevisions;
import dev.hodos.adapter.filesystem.RevisionException;
import dev.hodos.adapter.json.ChangesJson;
import dev.hodos.cli.compose.RevisionAssembly;
import dev.hodos.core.change.Change;
import dev.hodos.core.change.GraphDiff;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.profile.ProfileException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import org.jspecify.annotations.Nullable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

@Command(
    name = "diff",
    description =
        "Lists each requirement added, removed, changed or renamed between two revisions, by its"
            + " canonical id; the working tree when the later is left out.",
    mixinStandardHelpOptions = true)
final class DiffCommand implements Callable<Integer> {

  @Parameters(index = "0", paramLabel = "<earlier>", description = "The earlier revision.")
  private String earlier = "";

  @Parameters(
      index = "1",
      arity = "0..1",
      paramLabel = "<later>",
      description = "The later revision; the working tree when left out.")
  private @Nullable String later;

  @Option(
      names = "--tree",
      paramLabel = "<directory>",
      description = "The tree compared. Default `.`.")
  private Path root = Path.of(".");

  @Option(
      names = "--format",
      defaultValue = "human",
      paramLabel = "<format>",
      description = "human: one change per line; json: one JSON document.")
  private ReportFormat format = ReportFormat.HUMAN;

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    ReportFormat chosen = format.withoutFindings(spec.commandLine());
    try {
      GitRevisions revisions = new GitRevisions(root);
      RevisionAssembly assembly = new RevisionAssembly();
      List<Change> changes =
          new GraphDiff(NodeKind.REQUIREMENT)
              .compare(
                  assembly.tree(revisions.tree(earlier)),
                  assembly.tree(Optional.ofNullable(later).map(revisions::tree).orElse(root)));
      spec.commandLine()
          .getOut()
          .print(chosen == ReportFormat.JSON ? new ChangesJson().write(changes) : human(changes));
      spec.commandLine().getOut().flush();
      return 0;
    } catch (RevisionException | ConfigurationException | ProfileException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
  }

  private static String human(List<Change> changes) {
    StringBuilder out = new StringBuilder();
    changes.forEach(change ->
        out.append(change.kind().label())
            .append(' ')
            .append(change.id().value())
            .append(change.before().map(before -> " from " + before.value()).orElse(""))
            .append('\n'));
    return out.toString();
  }
}
