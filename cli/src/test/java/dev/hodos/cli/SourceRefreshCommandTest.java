package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.mcp.ToolServer;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.file.Path;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class SourceRefreshCommandTest {

  @TempDir private Path folder;

  @Test
  void serverOnGitRefAnswersSearchFromThatRevisionAndAfterRefreshFromTheNewOne() throws Exception {
    TestGitRepositoryBuilder repository = new TestGitRepositoryBuilder(folder.resolve("origin"));
    repository.commit(
        "openspec/specs/check/spec.md",
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    String cache = folder.resolve("sources").toString();
    String search =
        """
        {"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"search",\
        "arguments":{"query":"gate"},"_meta":{\
        "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
        "io.modelcontextprotocol/clientCapabilities":{}}}}
        """;
    CommandLine hodos = Hodos.commandLine();
    hodos.parseArgs("mcp", "--tree", repository.url(), "--ref", "main", "--cache", cache);
    McpCommand mcp = Objects.requireNonNull(hodos.getSubcommands().get("mcp")).getCommand();
    ToolServer server = mcp.server();
    StringWriter before = new StringWriter();
    server.serve(new StringReader(search), before);
    repository.commit(
        "openspec/specs/check/spec.md",
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL fail.\n");

    int exit =
        Hodos.commandLine()
            .execute("source", "refresh", repository.url(), "--ref", "main", "--cache", cache);
    StringWriter after = new StringWriter();
    server.serve(new StringReader(search), after);

    assertThat(exit).isZero();
    assertThat(before.toString()).contains("SHALL read").doesNotContain("SHALL fail");
    assertThat(after.toString()).contains("SHALL fail").doesNotContain("SHALL read");
  }

  @Test
  void refreshOfAnotherRefThanTheOneServedExitsTwoNamingTheUrlAndTheRef() throws Exception {
    TestGitRepositoryBuilder repository = new TestGitRepositoryBuilder(folder.resolve("origin"));
    repository.commit(
        "openspec/specs/check/spec.md",
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    String cache = folder.resolve("sources").toString();
    CommandLine hodos = Hodos.commandLine();
    hodos.parseArgs("mcp", "--tree", repository.url(), "--ref", "main", "--cache", cache);
    Objects.requireNonNull(hodos.getSubcommands().get("mcp")).<McpCommand>getCommand().server();
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(err))
            .execute("source", "refresh", repository.url(), "--ref", "other", "--cache", cache);

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).contains(repository.url(), "at `other`");
  }
}
