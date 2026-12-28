package dev.hodos.cli;

import dev.hodos.cli.compose.CacheAssembly;
import dev.hodos.cli.compose.CacheOptions;
import dev.hodos.core.index.LlmsTxt;
import java.nio.file.Path;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

@Command(
    name = "llms-txt",
    description =
        "Prints the flat index as llms.txt: a title, a summary and a link per requirement.",
    mixinStandardHelpOptions = true)
final class ExportLlmsTxtCommand implements Callable<Integer> {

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
    CacheAssembly cache = CacheAssembly.of(root, HodosCommand.locationsOf(spec), options);
    LlmsTxt.write(
        new Indexing(spec).index(root, false, cache).index(),
        piece -> spec.commandLine().getOut().printf("%s", piece));
    cache.finish();
    return 0;
  }
}
