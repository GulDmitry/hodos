package dev.hodos.adapter.mcp;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.page.Answer;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ToolServerTest {

  @Test
  void discoveryReturnsTheServerInstructions() {
    StringWriter out = new StringWriter();

    new ToolServer(
            (_, _, _, _) -> Answer.of(""),
            new Surface("1.0", "`abc` is a specification served read-only.", List.of(), List.of()),
            OptIns.none())
        .serve(
            new StringReader(
                """
                {"jsonrpc":"2.0","id":1,"method":"server/discover","params":{"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                """),
            out);

    assertThat(out.toString())
        .contains(
            "\"supportedVersions\":[\"2026-07-28\"]",
            "\"tools\":{",
            "\"instructions\":\"`abc` is a specification served read-only.\"");
  }

  @Test
  void toolListHoldsFiveReadToolsInOrderWithEveryParameterDescribed() {
    StringWriter out = new StringWriter();

    new ToolServer(
            (_, _, _, _) -> Answer.of(""),
            new Surface("1.0", "", List.of(), List.of()),
            OptIns.none())
        .serve(
            new StringReader(
                """
                {"jsonrpc":"2.0","id":2,"method":"tools/list","params":{"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                """),
            out);

    assertThat(out.toString())
        .containsSubsequence(
            "\"name\":\"index\"",
            "\"description\":\"Lists every requirement",
            "\"name\":\"route\"",
            "\"description\":\"Ranks the capabilities",
            "\"name\":\"search\"",
            "\"description\":\"Ranks the tree's nodes",
            "\"name\":\"open\"",
            "\"description\":\"Prints one to five nodes",
            "\"name\":\"neighbours\"",
            "\"description\":\"Lists the nodes one edge away")
        .contains("\"readOnlyHint\":true")
        .doesNotContain("\"name\":\"check\"")
        .contains(
            "\"query\":{\"type\":\"string\",\"description\":\"Words of what you look for.\"}",
            "\"id\":{\"type\":\"array\",\"description\":\"One to five node ids, as index,"
                + " route, search or neighbours print them.\",\"items\":{\"type\":\"string\"},"
                + "\"minItems\":1,\"maxItems\":5}",
            "\"required\":[\"id\"]",
            "\"required\":[\"query\"]");
  }

  @Test
  void kindAndEdgeAreEnumsOfTheProfilesKinds() {
    StringWriter out = new StringWriter();

    new ToolServer(
            (_, _, _, _) -> Answer.of(""),
            new Surface("1.0", "", List.of("requirement", "scenario"), List.of("links")),
            OptIns.none())
        .serve(
            new StringReader(
                """
                {"jsonrpc":"2.0","id":2,"method":"tools/list","params":{"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                """),
            out);

    assertThat(out.toString())
        .contains(
            "\"kind\":{\"type\":\"string\",\"description\":\"Only nodes of this kind.\","
                + "\"enum\":[\"requirement\",\"scenario\"]}",
            "\"edge\":{\"type\":\"string\",\"description\":\"Only edges of this kind.\","
                + "\"enum\":[\"links\"]}");
  }

  @Test
  void aLegacyInitializeReturnsTheInstructionsAndTheSameToolList() {
    StringWriter out = new StringWriter();

    new ToolServer(
            (_, _, _, _) -> Answer.of(""),
            new Surface("1.0", "`abc` is a specification served read-only.", List.of(), List.of()),
            OptIns.none())
        .serve(
            new StringReader(
                """
                {"jsonrpc":"2.0","id":1,"method":"initialize","params":{\
                "protocolVersion":"2025-06-18","capabilities":{},\
                "clientInfo":{"name":"c","version":"1"}}}
                {"jsonrpc":"2.0","method":"notifications/initialized"}

                {"jsonrpc":"2.0","id":2,"method":"tools/list","params":{}}
                """),
            out);

    assertThat(out.toString().lines())
        .satisfiesExactly(
            initialize ->
                assertThat(initialize)
                    .contains(
                        "\"protocolVersion\":\"2025-06-18\"",
                        "\"instructions\":\"`abc` is a specification served read-only.\""),
            list ->
                assertThat(list)
                    .containsSubsequence(
                        "\"name\":\"index\"",
                        "\"name\":\"route\"",
                        "\"name\":\"search\"",
                        "\"name\":\"open\"",
                        "\"name\":\"neighbours\"")
                    .contains("\"description\":\"Words of what you look for.\""));
  }

  @Test
  void appIndexSwitchedOnListsTasksAndTaskAfterTheFiveVerbsAndPassesTheIdsAsked() {
    StringWriter out = new StringWriter();

    new ToolServer(
            (_, _, _, _) -> Answer.of(""),
            new Surface("1.0", "", List.of(), List.of()),
            new OptIns(Optional.empty(), Optional.of(new FakeTasking())))
        .serve(
            new StringReader(
                """
                {"jsonrpc":"2.0","id":1,"method":"tools/list","params":{"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                {"jsonrpc":"2.0","id":2,"method":"tools/call","params":{"name":"task",\
                "arguments":{"id":["a","b"]},"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                """),
            out);

    assertThat(out.toString().lines())
        .satisfiesExactly(
            list ->
                assertThat(list)
                    .containsSubsequence(
                        "\"name\":\"neighbours\"", "\"name\":\"tasks\"", "\"name\":\"task\"")
                    .contains("confirm: human"),
            call -> assertThat(call).contains("\"text\":\"cards a,b\\n\""));
  }

  @Test
  void withoutTheAppIndexSwitchTheListHoldsNoTaskTool() {
    StringWriter out = new StringWriter();

    new ToolServer(
            (_, _, _, _) -> Answer.of(""),
            new Surface("1.0", "", List.of(), List.of()),
            OptIns.none())
        .serve(
            new StringReader(
                """
                {"jsonrpc":"2.0","id":1,"method":"tools/list","params":{"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                """),
            out);

    assertThat(out.toString())
        .contains("\"name\":\"neighbours\"")
        .doesNotContain("\"name\":\"task");
  }

  @Test
  void theCheckToolIsListedOnlyWhenSwitchedOn() {
    StringWriter out = new StringWriter();

    new ToolServer(
            (_, _, _, _) -> Answer.of(""),
            new Surface("1.0", "", List.of(), List.of()),
            OptIns.checking(scope -> Answer.of("a.md:1: broken [links] in " + scope + "\n")))
        .serve(
            new StringReader(
                """
                {"jsonrpc":"2.0","id":1,"method":"tools/list","params":{"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                {"jsonrpc":"2.0","id":2,"method":"tools/call","params":{"name":"check",\
                "arguments":{"scope":"../elsewhere"},"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                """),
            out);

    assertThat(out.toString().lines())
        .satisfiesExactly(
            list ->
                assertThat(list)
                    .containsSubsequence("\"name\":\"neighbours\"", "\"name\":\"check\""),
            call ->
                assertThat(call)
                    .contains("\"text\":\"`../elsewhere` leaves the tree\"", "\"isError\":true"));
  }

  @Test
  void callOfToolTheServerDoesNotListIsTheProtocolErrorNamingIt() {
    StringWriter out = new StringWriter();

    new ToolServer(
            (_, _, _, _) -> Answer.of(""),
            new Surface("1.0", "", List.of(), List.of()),
            OptIns.none())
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
            (verb, given, continued, _) ->
                Answer.of(verb.label() + " " + given + " " + continued.orElse("none")),
            new Surface("1.0", "", List.of(), List.of()),
            OptIns.none())
        .serve(
            new StringReader(
                """
                {"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"search",\
                "arguments":{"query":"gates","continue":"abc"},"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                {"jsonrpc":"2.0","id":2,"method":"tools/call","params":{"name":"open",\
                "arguments":{"id":["x"],"continue":""},"_meta":{\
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
  void whenToolGetsPageTokensThenItsAnswerIsCutThere() {
    StringWriter out = new StringWriter();

    new ToolServer(
            (verb, _, _, pageTokens) ->
                Answer.of(verb.label() + " page " + pageTokens.map(String::valueOf).orElse("none")),
            new Surface("1.0", "", List.of(), List.of()),
            OptIns.none())
        .serve(
            new StringReader(
                """
                {"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"search",\
                "arguments":{"query":"gates","page_tokens":100000},"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                {"jsonrpc":"2.0","id":2,"method":"tools/call","params":{"name":"open",\
                "arguments":{"id":["x"]},"_meta":{\
                "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                "io.modelcontextprotocol/clientCapabilities":{}}}}
                """),
            out);

    assertThat(out.toString().lines())
        .satisfiesExactly(
            search -> assertThat(search).contains("\"text\":\"search page 100000\""),
            open -> assertThat(open).contains("\"text\":\"open page none\""));
  }

  @Nested
  class Refusal {

    @Test
    void refusedAnswerIsToolErrorCarryingTheReason() {
      StringWriter out = new StringWriter();

      new ToolServer(
              (_, _, _, _) -> Answer.refused("no node has the id `x`"),
              new Surface("1.0", "", List.of(), List.of()),
              OptIns.none())
          .serve(
              new StringReader(
                  """
                  {"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"open",\
                  "arguments":{"id":["x"]},"_meta":{\
                  "io.modelcontextprotocol/protocolVersion":"2026-07-28",\
                  "io.modelcontextprotocol/clientCapabilities":{}}}}
                  """),
              out);

      assertThat(out.toString())
          .contains("\"text\":\"no node has the id `x`\"", "\"isError\":true");
    }

    @Test
    void lineThatIsNoJsonOrNoMessageGivesItsErrorAndBlankLinesAndNotificationsNoAnswer() {
      StringWriter out = new StringWriter();

      new ToolServer(
              (_, _, _, _) -> Answer.of(""),
              new Surface("1.0", "", List.of(), List.of()),
              OptIns.none())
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

  @Nested
  class Initialize {

    @Test
    void initializeCarryingTheProtocolVersionInItsMetaIsAnsweredAsModernRequest() {
      StringWriter out = new StringWriter();

      new ToolServer(
              (_, _, _, _) -> Answer.of(""),
              new Surface(
                  "1.0", "`abc` is a specification served read-only.", List.of(), List.of()),
              OptIns.none())
          .serve(
              new StringReader(
                  """
                  {"jsonrpc":"2.0","id":1,"method":"initialize","params":{\
                  "_meta":{"io.modelcontextprotocol/protocolVersion":"2026-07-28"}}}
                  """),
              out);

      assertThat(out.toString())
          .contains("_meta['io.modelcontextprotocol/clientCapabilities'] is required")
          .doesNotContain("\"instructions\"");
    }

    @Test
    void initializeWhoseMetaHoldsNoProtocolVersionIsStillLegacyHandshake() {
      StringWriter out = new StringWriter();

      new ToolServer(
              (_, _, _, _) -> Answer.of(""),
              new Surface(
                  "1.0", "`abc` is a specification served read-only.", List.of(), List.of()),
              OptIns.none())
          .serve(
              new StringReader(
                  """
                  {"jsonrpc":"2.0","id":1,"method":"initialize","params":{\
                  "protocolVersion":"2025-06-18","capabilities":{},\
                  "clientInfo":{"name":"c","version":"1"},"_meta":{"progressToken":7}}}
                  """),
              out);

      assertThat(out.toString()).contains("\"instructions\"");
    }
  }
}
