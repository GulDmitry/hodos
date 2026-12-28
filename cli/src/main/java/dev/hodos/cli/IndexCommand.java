package dev.hodos.cli;

import dev.hodos.adapter.index.IndexFolder;
import dev.hodos.cli.compose.CacheAssembly;
import dev.hodos.cli.compose.CacheOptions;
import dev.hodos.core.index.FlatIndex;
import dev.hodos.core.index.IndexShape;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

@Command(
    name = "index",
    description =
        "Compiles the tree into .hodos/index/ and prints the flat index: one line per"
            + " requirement.",
    mixinStandardHelpOptions = true)
final class IndexCommand implements Callable<Integer> {

  @Parameters(
      index = "0",
      defaultValue = ".",
      paramLabel = "<directory>",
      description = "The tree to read; the working directory when left out.")
  private Path root = Path.of(".");

  @Option(
      names = "--shape",
      defaultValue = "full",
      paramLabel = "<shape>",
      description =
          "How the printed index reads: ${COMPLETION-CANDIDATES}. Default: ${DEFAULT-VALUE}.")
  private IndexShape shape = IndexShape.FULL;

  @Option(
      names = "--write",
      description =
          "Asks the model for a line and queries of each requirement that has none kept or whose"
              + " text changed, keeps them in the file the key `index-summaries` names, and prints"
              + " no index. It is the one call to a model outside nav, proof and the advisory"
              + " check; no gate runs it.")
  private boolean write;

  @Option(
      names = "--rebuild",
      description =
          "Compiles every page again, whatever is kept: the index is the one an unchanged tree"
              + " would give.")
  private boolean rebuild;

  @Option(
      names = "--into",
      paramLabel = "<folder>",
      description = "Writes the index tables into this folder, not .hodos/index of the tree.")
  private Optional<Path> into = Optional.empty();

  @Mixin private final CacheOptions options = new CacheOptions();

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    CacheAssembly cache = CacheAssembly.of(root, HodosCommand.locationsOf(spec), options);
    Indexing.Indexed indexed =
        new Indexing(spec)
            .index(
                root,
                rebuild,
                cache,
                into.map(IndexFolder::at)
                    .orElseGet(
                        () -> new IndexFolder(HodosCommand.locationsOf(spec).stateFolder(root))));
    if (write) {
      int exit = new IndexWrite(spec, root).run(indexed);
      cache.finish();
      return exit;
    }
    new FlatIndex(indexed.configuration().caps().flatIndexTokens(), shape)
        .flat(indexed.index())
        .forEach(line -> spec.commandLine().getOut().printf("%s", line));
    cache.finish();
    return 0;
  }
}
