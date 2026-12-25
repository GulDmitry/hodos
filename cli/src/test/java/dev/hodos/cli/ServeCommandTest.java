package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.mcp.HttpEndpoints;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.net.InetAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import picocli.CommandLine;

class ServeCommandTest {

  @TempDir private Path root;

  @Test
  void theSameToolsAnswerOverStandardInputAndOverHttp() throws Exception {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    String call =
        """
        {"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"open",\
        "arguments":{"id":["check#requirement:gates"]},"_meta":{\
        "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
        "io.modelcontextprotocol/clientCapabilities":{}}}}
        """;
    CommandLine hodos = Hodos.commandLine();
    hodos.parseArgs("mcp", "--tree", root.toString());
    McpCommand mcp = Objects.requireNonNull(hodos.getSubcommands().get("mcp")).getCommand();
    StringWriter stdio = new StringWriter();
    mcp.server().serve(new StringReader(call), stdio);
    CommandLine served = Hodos.commandLine();
    served.parseArgs("serve", "--tree", "specs=" + root, "--port", "0");
    ServeCommand serve = Objects.requireNonNull(served.getSubcommands().get("serve")).getCommand();

    try (HttpEndpoints endpoints = serve.endpoints(Optional.empty());
        HttpClient client = HttpClient.newHttpClient()) {
      URI base = endpoints.start();
      HttpResponse<String> response =
          client.send(
              HttpRequest.newBuilder(base.resolve("/specs/mcp"))
                  .header("Content-Type", "application/json")
                  .header("Accept", "application/json, text/event-stream")
                  .header("MCP-Protocol-Version", "2026-07-28")
                  .header("Mcp-Method", "tools/call")
                  .header("Mcp-Name", "open")
                  .POST(BodyPublishers.ofString(call))
                  .build(),
              BodyHandlers.ofString());

      assertThat(stdio.toString())
          .contains("\"text\":\"### Requirement: Gates\\nA gate SHALL read.\\n\"");
      assertThat(response.body())
          .contains("\"text\":\"### Requirement: Gates\\nA gate SHALL read.\\n\"");
    }
  }

  @ParameterizedTest
  @CsvSource({"2026-07-28", "2025-06-18"})
  void requestByGetOrDeleteIsRefusedWith405InEitherEra(String version) throws Exception {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    CommandLine served = Hodos.commandLine();
    served.parseArgs("serve", "--tree", "specs=" + root, "--port", "0");
    ServeCommand serve = Objects.requireNonNull(served.getSubcommands().get("serve")).getCommand();

    try (HttpEndpoints endpoints = serve.endpoints(Optional.empty());
        HttpClient client = HttpClient.newHttpClient()) {
      URI base = endpoints.start();
      HttpResponse<String> get =
          client.send(
              HttpRequest.newBuilder(base.resolve("/specs/mcp"))
                  .header("MCP-Protocol-Version", version)
                  .GET()
                  .build(),
              BodyHandlers.ofString());
      HttpResponse<String> delete =
          client.send(
              HttpRequest.newBuilder(base.resolve("/specs/mcp"))
                  .header("MCP-Protocol-Version", version)
                  .DELETE()
                  .build(),
              BodyHandlers.ofString());

      assertThat(get.statusCode()).isEqualTo(405);
      assertThat(delete.statusCode()).isEqualTo(405);
    }
  }

  @Test
  void anOlderClientOverHttpGetsTheSameTool() throws Exception {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    CommandLine served = Hodos.commandLine();
    served.parseArgs("serve", "--tree", "specs=" + root, "--port", "0");
    ServeCommand serve = Objects.requireNonNull(served.getSubcommands().get("serve")).getCommand();

    try (HttpEndpoints endpoints = serve.endpoints(Optional.empty());
        HttpClient client = HttpClient.newHttpClient()) {
      URI base = endpoints.start();
      HttpResponse<String> response =
          client.send(
              HttpRequest.newBuilder(base.resolve("/specs/mcp"))
                  .header("Content-Type", "application/json")
                  .header("Accept", "application/json, text/event-stream")
                  .header("MCP-Protocol-Version", "2025-06-18")
                  .POST(
                      BodyPublishers.ofString(
                          """
                          {"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"open",\
                          "arguments":{"id":["check#requirement:gates"]}}}
                          """))
                  .build(),
              BodyHandlers.ofString());

      assertThat(response.body())
          .contains("\"text\":\"### Requirement: Gates\\nA gate SHALL read.\\n\"");
    }
  }

  @Test
  void hostOtherThanLoopbackWithoutTokenExitsWith2NamingTheVariable() throws IOException {
    StringWriter err = new StringWriter();
    String documentation =
        InetAddress.getByAddress(new byte[] {(byte) 192, 0, 2, 1}).getHostAddress();

    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(err))
            .execute("serve", "--tree", "specs=" + root, "--host", documentation);

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).contains("HODOS_MCP_TOKEN");
  }
}
