package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class McpCommandTest {

  @TempDir private Path root;

  @Test
  void toolOpenAndCommandOpenReturnTheSameTextForOneId() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    CommandLine hodos = Hodos.commandLine();
    hodos.parseArgs("mcp", "--tree", root.toString());
    McpCommand mcp = Objects.requireNonNull(hodos.getSubcommands().get("mcp")).getCommand();
    StringWriter tool = new StringWriter();
    StringWriter command = new StringWriter();

    mcp.server()
        .serve(
            new StringReader(
                """
                {"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"open",\
                "arguments":{"id":"check#requirement:gates"},"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                """),
            tool);
    Hodos.commandLine()
        .setOut(new PrintWriter(command))
        .execute("open", "check#requirement:gates", "--tree", root.toString());

    assertThat(command.toString()).isEqualTo("### Requirement: Gates\nA gate SHALL read.\n");
    assertThat(tool.toString())
        .contains("\"text\":\"### Requirement: Gates\\nA gate SHALL read.\\n\"")
        .contains("\"isError\":false");
  }

  @Test
  void toolResultPastTheCapIsCutAndCarriesContinuationId() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    Files.writeString(root.resolve("hodos.yml"), "caps: {open-tokens: 2}\n");
    CommandLine hodos = Hodos.commandLine();
    hodos.parseArgs("mcp", "--tree", root.toString());
    McpCommand mcp = Objects.requireNonNull(hodos.getSubcommands().get("mcp")).getCommand();
    StringWriter out = new StringWriter();

    mcp.server()
        .serve(
            new StringReader(
                """
                {"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"open",\
                "arguments":{"id":"check#requirement:gates"},"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                """),
            out);

    assertThat(out.toString()).contains("\\ncontinuation: ").doesNotContain("SHALL read");
  }
}
