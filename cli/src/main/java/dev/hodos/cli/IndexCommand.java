package dev.hodos.cli;

import dev.hodos.core.index.FlatIndex;
import dev.hodos.core.index.IndexShape;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Optional;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.ITypeConverter;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;
import picocli.CommandLine.TypeConversionException;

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

  @Option(
      names = "--shape",
      defaultValue = "full",
      paramLabel = "<shape>",
      converter = ShapeLabel.class,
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

  @Mixin private final CacheOptions options = new CacheOptions();

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    CacheAssembly cache = CacheAssembly.of(root, options);
    Indexing.Indexed indexed = new Indexing(spec).index(root, true, cache);
    if (write) {
      int exit = new IndexWrite(spec, root).run(indexed);
      cache.finish();
      return exit;
    }
    FlatIndex flat = new FlatIndex(indexed.configuration().caps().flatIndexTokens(), shape);
    String rendered = flat.renderAll(indexed.index());
    Optional<String> over = flat.overAny(indexed.index());
    over.ifPresentOrElse(
        message -> spec.commandLine().getErr().printf("%s\n", message),
        () -> spec.commandLine().getOut().printf("%s", rendered));
    cache.finish();
    return over.isPresent() ? 1 : 0;
  }

  static final class ShapeLabel implements ITypeConverter<IndexShape> {
    @Override
    public IndexShape convert(String value) {
      return Arrays.stream(IndexShape.values())
          .filter(each -> each.label().equalsIgnoreCase(value))
          .findFirst()
          .orElseThrow(() ->
              new TypeConversionException(
                  "expected one of "
                      + Arrays.stream(IndexShape.values()).map(IndexShape::label).toList()
                      + " but was '"
                      + value
                      + "'"));
    }
  }
}
