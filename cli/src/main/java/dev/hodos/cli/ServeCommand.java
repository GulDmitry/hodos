package dev.hodos.cli;

import dev.hodos.adapter.mcp.Binding;
import dev.hodos.adapter.mcp.HttpEndpoints;
import dev.hodos.adapter.mcp.ToolServer;
import dev.hodos.cli.compose.CacheOptions;
import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import picocli.CommandLine.Command;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Spec;

@Command(
    name = "serve",
    description =
        "Serves each tree's verbs as read-only MCP tools over Streamable HTTP, at `/<name>/mcp`.",
    mixinStandardHelpOptions = true)
final class ServeCommand implements Callable<Integer> {

  private static final String TOKEN = "HODOS_MCP_TOKEN";

  @Option(
      names = "--tree",
      required = true,
      paramLabel = "<name>=<folder or git URL>",
      description = "A tree and the name of its path; a git URL is read at `--ref`.")
  private Map<String, String> trees = new LinkedHashMap<>();

  @Option(names = "--host", paramLabel = "<host>", description = "Default the loopback address.")
  private String host = InetAddress.getLoopbackAddress().getHostAddress();

  @Option(names = "--port", paramLabel = "<port>", description = "Default `7430`.")
  private int port = 7430;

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
  public Integer call() throws InterruptedException {
    Optional<String> token = Optional.ofNullable(System.getenv(TOKEN)).filter(t -> !t.isBlank());
    try (HttpEndpoints endpoints = endpoints(token)) {
      URI base = endpoints.start();
      trees
          .keySet()
          .forEach(name -> spec.commandLine().getOut().println(base.resolve("/" + name + "/mcp")));
      spec.commandLine().getOut().flush();
      new CountDownLatch(1).await();
    }
    return 0;
  }

  HttpEndpoints endpoints(Optional<String> token) {
    if (token.isEmpty() && !loopback()) {
      throw new ParameterException(
          spec.commandLine(), "A host other than loopback needs a token: set " + TOKEN);
    }
    Serving serving = new Serving(spec, options, new Serving.Switched(check, appIndex));
    Map<String, ToolServer> servers = new LinkedHashMap<>();
    trees.forEach((name, location) -> {
      if (!name.matches("[A-Za-z0-9._-]+")) {
        throw new ParameterException(
            spec.commandLine(), "A tree's name is letters, digits, `.`, `_` or `-`: " + name);
      }
      servers.put(name, serving.server(sources.folder(location), name));
    });
    return HttpEndpoints.serving(servers, new Binding(host, port, token));
  }

  private boolean loopback() {
    try {
      return InetAddress.getByName(host).isLoopbackAddress();
    } catch (UnknownHostException e) {
      throw new ParameterException(spec.commandLine(), "No such host: " + host, e);
    }
  }
}
