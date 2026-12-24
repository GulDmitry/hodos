package dev.hodos.cli;

import dev.hodos.adapter.mcp.Asking;
import dev.hodos.adapter.mcp.ToolServer;
import dev.hodos.core.index.Answer;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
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

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    server()
        .serve(
            new InputStreamReader(System.in, StandardCharsets.UTF_8), spec.commandLine().getOut());
    return 0;
  }

  ToolServer server() {
    Asking asking =
        (verb, given, continued) -> {
          try {
            return new Indexing(spec).index(root, false).verbs().answer(verb, given, continued);
          } catch (ParameterException e) {
            return Answer.refused(String.valueOf(e.getMessage()));
          }
        };
    return new ToolServer(asking, new ManifestVersion().getVersion()[0]);
  }
}
