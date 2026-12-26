package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.SortedMap;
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
                "arguments":{"id":["check#requirement:gates"]},"_meta":{\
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
                "arguments":{"id":["check#requirement:gates"]},"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                """),
            out);

    assertThat(out.toString()).contains("\\ncontinuation: ").doesNotContain("SHALL read");
  }

  @Test
  void taskToolReturnsTheCardFileAsWritten() throws IOException {
    Files.createDirectories(root.resolve("api"));
    Files.writeString(root.resolve("hodos.yml"), "layers:\n  openapi: [api/openapi.yaml]\n");
    Files.writeString(
        root.resolve("api/openapi.yaml"),
        "openapi: 3.1.0\npaths:\n  /orders:\n    post:\n      summary: place an order\n");
    Files.createDirectories(root.resolve("openspec/specs/orders"));
    Files.writeString(
        root.resolve("openspec/specs/orders/spec.md"),
        """
        # orders Specification

        ## Requirements

        ### Requirement: An order is placed
        A buyer SHALL place an order with `POST /orders`.
        """);
    Hodos.commandLine()
        .setOut(new PrintWriter(new StringWriter()))
        .execute("app-index", root.toString());
    CommandLine hodos = Hodos.commandLine();
    hodos.parseArgs("mcp", "--tree", root.toString(), "--app-index");
    McpCommand mcp = Objects.requireNonNull(hodos.getSubcommands().get("mcp")).getCommand();
    StringWriter out = new StringWriter();

    mcp.server()
        .serve(
            new StringReader(
                """
                {"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"task",\
                "arguments":{"id":["orders#requirement:an-order-is-placed"]},"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                """),
            out);

    assertThat(out.toString())
        .contains(
            "\"text\":\""
                + Files.readString(
                        root.resolve("app-index/cards/orders-requirement-an-order-is-placed.md"))
                    .replace("\n", "\\n")
                + "\"");
  }

  @Test
  void appIndexSwitchedOnOverTreeWithNoneIsRefusedNamingIt() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    StringWriter err = new StringWriter();

    int exit =
        Hodos.commandLine()
            .setErr(new PrintWriter(err))
            .execute("mcp", "--tree", root.toString(), "--app-index");

    assertThat(exit).isEqualTo(2);
    assertThat(err.toString()).contains("No app index is stored at app-index/app-index.json");
  }

  @Test
  void checkOverChangeFolderWithBrokenLinkReturnsThatOneFinding() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    Files.createDirectories(root.resolve("openspec/changes/abc-42"));
    Files.writeString(
        root.resolve("openspec/changes/abc-42/proposal.md"),
        "# Proposal\n\nSee [the gates](missing.md).\n");
    CommandLine hodos = Hodos.commandLine();
    hodos.parseArgs("mcp", "--tree", root.toString(), "--check");
    McpCommand mcp = Objects.requireNonNull(hodos.getSubcommands().get("mcp")).getCommand();
    StringWriter out = new StringWriter();

    mcp.server()
        .serve(
            new StringReader(
                """
                {"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"check",\
                "arguments":{"scope":"openspec/changes/abc-42"},"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                """),
            out);

    assertThat(out.toString())
        .contains(
            "\"text\":\"openspec/changes/abc-42/proposal.md:3: link `missing.md` reaches no file"
                + " [links]\\n\"",
            "\"isError\":false");
  }

  @Test
  void checkOverTheWholeTreeWithBrokenLinkReturnsThatFinding() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    Files.writeString(root.resolve("README.md"), "# Tree\n\nSee [the gates](missing.md).\n");
    CommandLine hodos = Hodos.commandLine();
    hodos.parseArgs("mcp", "--tree", root.toString(), "--check");
    StringWriter out = new StringWriter();

    Objects.requireNonNull(hodos.getSubcommands().get("mcp"))
        .<McpCommand>getCommand()
        .server()
        .serve(
            new StringReader(
                """
                {"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"check",\
                "arguments":{"scope":"."},"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                """),
            out);

    assertThat(out.toString())
        .contains(
            "\"text\":\"README.md:3: link `missing.md` reaches no file [links]\\n",
            "\"isError\":false");
  }

  @Test
  void checkOverNodeIdReturnsOnlyTheFindingsInsideItsSpan() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        """
        # check Specification

        ## Purpose

        See [the outside](outside.md).

        ## Requirements

        ### Requirement: Gates
        A gate SHALL read [the inside](inside.md).
        """);
    CommandLine hodos = Hodos.commandLine();
    hodos.parseArgs("mcp", "--tree", root.toString(), "--check");
    StringWriter out = new StringWriter();

    Objects.requireNonNull(hodos.getSubcommands().get("mcp"))
        .<McpCommand>getCommand()
        .server()
        .serve(
            new StringReader(
                """
                {"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"check",\
                "arguments":{"scope":"check#requirement:gates"},"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                """),
            out);

    assertThat(out.toString())
        .contains("inside.md` reaches no file [links]\\n\"", "\"isError\":false")
        .doesNotContain("outside.md");
  }

  @Test
  void checkOverFileWithNoFindingAnswersNoFinding() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    Files.writeString(
        root.resolve("README.md"), "# Tree\n\n[check](openspec/specs/check/spec.md)\n");
    CommandLine hodos = Hodos.commandLine();
    hodos.parseArgs("mcp", "--tree", root.toString(), "--check");
    StringWriter out = new StringWriter();

    Objects.requireNonNull(hodos.getSubcommands().get("mcp"))
        .<McpCommand>getCommand()
        .server()
        .serve(
            new StringReader(
                """
                {"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"check",\
                "arguments":{"scope":"README.md"},"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                """),
            out);

    assertThat(out.toString()).contains("\"text\":\"No finding.\\n\"", "\"isError\":false");
  }

  @Test
  void checkOverScopeThatIsNoFileFolderOrNodeIdIsRefusedNamingIt() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    CommandLine hodos = Hodos.commandLine();
    hodos.parseArgs("mcp", "--tree", root.toString(), "--check");
    StringWriter out = new StringWriter();

    Objects.requireNonNull(hodos.getSubcommands().get("mcp"))
        .<McpCommand>getCommand()
        .server()
        .serve(
            new StringReader(
                """
                {"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"check",\
                "arguments":{"scope":"cart#requirement:checkout"},"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                """),
            out);

    assertThat(out.toString())
        .contains(
            "\"text\":\"`cart#requirement:checkout` is no file, folder or node id of the tree\"",
            "\"isError\":true");
  }

  @Test
  void noToolCallChangesFileOfTheTree() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n### Requirement: Gates\nA gate SHALL read.\n");
    Files.writeString(
        root.resolve("README.md"), "# Tree\n\n[check](openspec/specs/check/spec.md)\n");
    CommandLine hodos = Hodos.commandLine();
    hodos.parseArgs("mcp", "--tree", root.toString(), "--check");
    McpCommand mcp = Objects.requireNonNull(hodos.getSubcommands().get("mcp")).getCommand();
    StringWriter out = new StringWriter();
    SortedMap<String, String> before = new TestTextsBuilder(root).texts();

    mcp.server()
        .serve(
            new StringReader(
                """
                {"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"index",\
                "arguments":{},"_meta":{"io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                {"jsonrpc":"2.0","id":2,"method":"tools/call","params":{"name":"route",\
                "arguments":{"task":"gates"},"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                {"jsonrpc":"2.0","id":3,"method":"tools/call","params":{"name":"search",\
                "arguments":{"query":"gates"},"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                {"jsonrpc":"2.0","id":4,"method":"tools/call","params":{"name":"open",\
                "arguments":{"id":["check#requirement:gates"]},"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                {"jsonrpc":"2.0","id":5,"method":"tools/call","params":{"name":"neighbours",\
                "arguments":{"id":"check#requirement:gates"},"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                {"jsonrpc":"2.0","id":6,"method":"tools/call","params":{"name":"check",\
                "arguments":{"scope":"."},"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                """),
            out);

    assertThat(out.toString().lines())
        .hasSize(6)
        .allMatch(line -> line.contains("\"isError\":false"));
    assertThat(new TestTextsBuilder(root).texts()).isEqualTo(before);
  }
}
