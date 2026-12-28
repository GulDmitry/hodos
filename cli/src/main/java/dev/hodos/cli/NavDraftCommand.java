package dev.hodos.cli;

import dev.hodos.adapter.filesystem.GitHistory;
import dev.hodos.adapter.nav.CaseWriter;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.UnknownKindException;
import dev.hodos.core.nav.Case;
import dev.hodos.nav.Drafter;
import dev.hodos.nav.EdgeCases;
import java.nio.file.Path;
import java.util.List;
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
    name = "draft",
    description = "Writes a draft case for each archived change; an existing case file is kept.",
    mixinStandardHelpOptions = true)
final class NavDraftCommand implements Callable<Integer> {

  @Parameters(
      index = "0",
      paramLabel = "<cases>",
      description = "The directory the cases are written to.")
  private Path directory;

  @Option(names = "--tree", paramLabel = "<directory>", description = "The tree; default `.`.")
  private Path root = Path.of(".");

  @Option(
      names = "--edges",
      split = ",",
      paramLabel = "<kinds>",
      description =
          "Draft one case per non-requirement node with edges of these kinds to requirements,"
              + " instead of one per archived change; its title is the task, its targets the gold.")
  private List<String> edges = List.of();

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    Indexing.Indexed indexed = new Indexing(spec).index(root, false);
    List<Case> drafted =
        edges.isEmpty()
            ? new Drafter(new GitHistory(root)).draft(indexed.tree())
            : new EdgeCases(kinds()).draft(indexed.tree());
    int written = new CaseWriter().write(directory, drafted);
    spec.commandLine()
        .getOut()
        .printf("%d cases drafted, %d written to %s%n", drafted.size(), written, directory);
    return 0;
  }

  private Set<EdgeKind> kinds() {
    try {
      return edges.stream()
          .map(name -> EdgeKind.named(name, "--edges"))
          .collect(Collectors.toSet());
    } catch (UnknownKindException e) {
      throw new ParameterException(spec.commandLine(), e.getMessage(), e);
    }
  }
}
