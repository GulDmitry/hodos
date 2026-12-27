package dev.hodos.cli;

import dev.hodos.adapter.mcp.ToolServer;
import dev.hodos.cli.compose.CacheOptions;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Spec;

@Command(
    name = "mcp",
    description = "Serves the index's verbs as read-only MCP tools over standard input and output.",
    mixinStandardHelpOptions = true)
final class McpCommand implements Callable<Integer> {

  @Option(
      names = "--tree",
      paramLabel = "<folder or git URL>",
      description = "The tree, a folder or a git URL at `--ref`; default `.`.")
  private String location = ".";

  @Option(
      names = "--name",
      paramLabel = "<name>",
      description = "The tree's name in the server's instructions; default its folder's name.")
  private String name = "";

  @Option(names = "--check", description = "Serves the tool `check` beside the verbs.")
  private boolean check;

  @Option(
      names = "--app-index",
      description =
          "Serves the tools `tasks` and `task` over the stored app index beside the verbs.")
  private boolean appIndex;

  @Mixin private final CacheOptions options = new CacheOptions();

  @Mixin private final SourceOptions sources = new SourceOptions();

  @Spec private CommandSpec spec;

  @Override
  public Integer call() {
    server()
        .serve(
            new InputStreamReader(System.in, StandardCharsets.UTF_8), spec.commandLine().getOut());
    return 0;
  }

  ToolServer server() {
    return new Serving(spec, options, new Serving.Switched(check, appIndex))
        .server(sources.folder(location), name.isEmpty() ? Serving.named(location) : name);
  }
}
