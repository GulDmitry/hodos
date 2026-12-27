package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class McpOwnTest {

  @TempDir private Path root;

  @Test
  void whenTheServerAnswersWithinItsLimitsThenTheExitIsZeroAndNothingIsPrinted()
      throws IOException {
    Files.writeString(root.resolve("README.md"), "# Project\n");
    StringWriter printed = new StringWriter();
    String meta =
        "\"_meta\":{\"io.modelcontextprotocol/protocolVersion\":\"2026-07-28\","
            + "\"io.modelcontextprotocol/clientCapabilities\":{}}";

    int exit =
        McpOwn.run(
            new String[] {"mcp", "--tree", root.toString(), "--check"},
            new StringReader(
                "{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"server/discover\",\"params\":{"
                    + meta
                    + "}}\n"
                    + "{\"jsonrpc\":\"2.0\",\"id\":2,\"method\":\"tools/list\",\"params\":{"
                    + meta
                    + "}}\n"
                    + "{\"jsonrpc\":\"2.0\",\"id\":3,\"method\":\"tools/call\",\"params\":{"
                    + "\"name\":\"index\",\"arguments\":{},"
                    + meta
                    + "}}\n"
                    + "{\"jsonrpc\":\"2.0\",\"id\":4,\"method\":\"tools/call\",\"params\":{"
                    + "\"name\":\"check\",\"arguments\":{\"scope\":\".\"},"
                    + meta
                    + "}}\n"),
            new PrintWriter(printed));

    assertThat(printed.toString()).isEmpty();
    assertThat(exit).isZero();
  }

  @Test
  void whenTheServerIsAskedNothingThenTheExitIsOneAndEveryFailureIsPrinted() {
    StringWriter printed = new StringWriter();

    int exit =
        McpOwn.run(
            new String[] {"mcp", "--tree", root.toString(), "--check"},
            new StringReader(""),
            new PrintWriter(printed, true));

    assertThat(printed.toString()).contains("the instructions hold 0 characters");
    assertThat(exit).isEqualTo(1);
  }
}
