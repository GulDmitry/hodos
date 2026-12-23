package dev.hodos.cli;

import dev.hodos.core.index.FlatIndex;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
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

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    Indexing.Indexed indexed = new Indexing(spec).index(root, true);
    FlatIndex flat = new FlatIndex(indexed.configuration().caps().flatIndexTokens());
    String rendered = flat.render(indexed.index());
    Optional<String> over = flat.over(rendered);
    over.ifPresentOrElse(
        message -> spec.commandLine().getErr().printf("%s\n", message),
        () -> spec.commandLine().getOut().printf("%s", rendered));
    return over.isPresent() ? 1 : 0;
  }
}
