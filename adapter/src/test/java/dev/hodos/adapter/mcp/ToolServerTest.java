package dev.hodos.adapter.mcp;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.index.Answer;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.List;
import org.junit.jupiter.api.Test;

class ToolServerTest {

  @Test
  void discoverListsFiveToolsInTheOrderIndexRouteSearchOpenNeighbours() {
    StringWriter out = new StringWriter();

    new ToolServer((_, _, _) -> Answer.of(""), "1.0")
        .serve(
            new StringReader(
                """
                {"jsonrpc":"2.0","id":1,"method":"server/discover","params":{"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                {"jsonrpc":"2.0","id":2,"method":"tools/list","params":{"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                """),
            out);

    List<String> lines = out.toString().lines().toList();
    assertThat(lines).hasSize(2);
    assertThat(lines.getFirst()).contains("\"supportedVersions\":[\"2026-07-28\"]", "\"tools\":{");
    assertThat(lines.getLast().split("\"inputSchema\":", -1)).hasSize(6);
    assertThat(lines.getLast())
        .containsSubsequence(
            "\"name\":\"index\"",
            "\"name\":\"route\"",
            "\"name\":\"search\"",
            "\"name\":\"open\"",
            "\"name\":\"neighbours\"")
        .contains("\"readOnlyHint\":true", "\"query\":{\"type\":\"string\"}");
  }

  @Test
  void callOfToolTheServerDoesNotListIsTheProtocolErrorNamingIt() {
    StringWriter out = new StringWriter();

    new ToolServer((_, _, _) -> Answer.of(""), "1.0")
        .serve(
            new StringReader(
                """
                {"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"export",\
                "arguments":{},"_meta":{"io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                """),
            out);

    assertThat(out.toString()).contains("\"code\":-32602", "Unknown tool: export");
  }

  @Test
  void toolCallGivesItsVerbEveryParameterInOrderAndTheContinuationIdOnlyWhenGiven() {
    StringWriter out = new StringWriter();

    new ToolServer(
            (verb, given, continued) ->
                Answer.of(verb.label() + " " + given + " " + continued.orElse("none")),
            "1.0")
        .serve(
            new StringReader(
                """
                {"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"search",\
                "arguments":{"query":"gates","continue":"abc"},"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                {"jsonrpc":"2.0","id":2,"method":"tools/call","params":{"name":"open",\
                "arguments":{"id":"x","continue":""},"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                """),
            out);

    assertThat(out.toString().lines())
        .satisfiesExactly(
            search -> assertThat(search).contains("\"text\":\"search [gates, ] abc\""),
            open -> assertThat(open).contains("\"text\":\"open [x] none\""));
  }

  @Test
  void refusedAnswerIsToolErrorCarryingTheReason() {
    StringWriter out = new StringWriter();

    new ToolServer((_, _, _) -> Answer.refused("no node has the id `x`"), "1.0")
        .serve(
            new StringReader(
                """
                {"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"open",\
                "arguments":{"id":"x"},"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                """),
            out);

    assertThat(out.toString()).contains("\"text\":\"no node has the id `x`\"", "\"isError\":true");
  }

  @Test
  void lineThatIsNoJsonOrNoMessageGivesItsErrorAndBlankLinesAndNotificationsNoAnswer() {
    StringWriter out = new StringWriter();

    new ToolServer((_, _, _) -> Answer.of(""), "1.0")
        .serve(
            new StringReader(
                """
                {"jsonrpc":"2.0","method":"notifications/cancelled","params":{"requestId":1}}

                not json
                [1]
                """),
            out);

    assertThat(out.toString().lines())
        .satisfiesExactly(
            parse -> assertThat(parse).contains("\"code\":-32700"),
            invalid -> assertThat(invalid).contains("\"code\":-32600"));
  }
}
