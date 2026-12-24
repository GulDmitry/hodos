package dev.hodos.cli;

import dev.hodos.adapter.filesystem.GitHistory;
import dev.hodos.adapter.nav.CaseWriter;
import dev.hodos.core.nav.Case;
import dev.hodos.nav.Drafter;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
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

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    Indexing.Indexed indexed = new Indexing(spec).index(root, false);
    List<Case> drafted = new Drafter(new GitHistory(root)).draft(indexed.tree());
    int written = new CaseWriter().write(directory, drafted);
    spec.commandLine()
        .getOut()
        .printf("%d cases drafted, %d written to %s%n", drafted.size(), written, directory);
    return 0;
  }
}
