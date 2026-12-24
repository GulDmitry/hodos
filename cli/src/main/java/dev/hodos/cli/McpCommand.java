package dev.hodos.cli;

import dev.hodos.adapter.mcp.ToolServer;
import dev.hodos.core.index.Answer;
import dev.hodos.core.index.Verb;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Spec;

@Command(
    name = "mcp",
    description = "Serves the index's verbs as read-only MCP tools over standard input and output.",
    mixinStandardHelpOptions = true)
final class McpCommand implements Callable<Integer> {

  @Option(names = "--tree", paramLabel = "<directory>", description = "The tree; default `.`.")
  private Path root = Path.of(".");

  @Mixin private final CacheOptions options = new CacheOptions();

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    server()
        .serve(
            new InputStreamReader(System.in, StandardCharsets.UTF_8), spec.commandLine().getOut());
    return 0;
  }

  ToolServer server() {
    return new ToolServer(this::answer, new ManifestVersion().getVersion()[0]);
  }

  private Answer answer(Verb verb, List<String> given, Optional<String> continued) {
    CacheAssembly cache = CacheAssembly.of(root, options);
    try {
      return new Indexing(spec).index(root, false, cache).verbs().answer(verb, given, continued);
    } catch (ParameterException e) {
      return Answer.refused(String.valueOf(e.getMessage()));
    } finally {
      cache.finish();
    }
  }
}
