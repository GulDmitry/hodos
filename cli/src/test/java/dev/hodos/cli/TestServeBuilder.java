package dev.hodos.cli;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import picocli.CommandLine;

final class TestServeBuilder {

  private final Path root;

  TestServeBuilder(Path root) {
    this.root = root;
  }

  private void gatesSpec() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
  }

  ServeCommand serve() throws IOException {
    gatesSpec();
    CommandLine served = Hodos.commandLine();
    served.parseArgs("serve", "--tree", "specs=" + root, "--port", "0");
    return Objects.requireNonNull(served.getSubcommands().get("serve")).getCommand();
  }

  HttpRequest.Builder jsonRequest(URI base, String protocolVersion) {
    return HttpRequest.newBuilder(base.resolve("/specs/mcp"))
        .header("Content-Type", "application/json")
        .header("Accept", "application/json, text/event-stream")
        .header("MCP-Protocol-Version", protocolVersion);
  }
}
