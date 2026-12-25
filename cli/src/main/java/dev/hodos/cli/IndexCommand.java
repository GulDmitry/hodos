package dev.hodos.cli;

import dev.hodos.core.index.FlatIndex;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

@Command(
    name = "index",
    description =
        "Compiles the tree into .hodos/index.json and prints the flat index: one line per"
            + " requirement.",
    mixinStandardHelpOptions = true)
final class IndexCommand implements Callable<Integer> {

  @Parameters(
      index = "0",
      defaultValue = ".",
      paramLabel = "<directory>",
      description = "The tree to read; the working directory when left out.")
  private Path root = Path.of(".");

  @Mixin private final CacheOptions options = new CacheOptions();

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    CacheAssembly cache = CacheAssembly.of(root, options);
    Indexing.Indexed indexed = new Indexing(spec).index(root, true, cache);
    FlatIndex flat = new FlatIndex(indexed.configuration().caps().flatIndexTokens());
    String rendered = flat.renderAll(indexed.index());
    Optional<String> over = flat.overAny(indexed.index());
    over.ifPresentOrElse(
        message -> spec.commandLine().getErr().printf("%s\n", message),
        () -> spec.commandLine().getOut().printf("%s", rendered));
    cache.finish();
    return over.isPresent() ? 1 : 0;
  }
}
