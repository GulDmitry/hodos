package dev.hodos.adapter.anthropic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.adapter.http.FakeHttp;
import dev.hodos.adapter.http.HttpAnswer;
import dev.hodos.core.config.ModelSettings;
import dev.hodos.core.port.Conversation;
import dev.hodos.core.port.Prompt;
import dev.hodos.core.port.ToolCall;
import dev.hodos.core.port.ToolDefinition;
import dev.hodos.core.port.ToolResult;
import dev.hodos.core.port.Turn;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class MessagesModelTest {

  private final ModelSettings hosted =
      new ModelSettings(
          "anthropic-messages",
          Optional.of(URI.create("https://api.example.com/v1")),
          "abc-small",
          false,
          Optional.of("ABC_KEY"),
          Optional.empty(),
          Optional.empty());
  private final Conversation asked =
      new Conversation("Find.", List.of(new Prompt("Which rule holds?")), List.of());

  @Test
  void keyIsSentInItsHeaderToTheConfiguredEndpointWithinTheTimeLeft() {
    FakeHttp http = new FakeHttp(new HttpAnswer(200, "{\"content\":[]}"));

    new MessagesModel(http, hosted, "sk-abc-42").next(asked, Duration.ofSeconds(500));

    assertThat(http.sent())
        .extracting(FakeHttp.Sent::uri, FakeHttp.Sent::headers, FakeHttp.Sent::within)
        .containsExactly(
            tuple(
                URI.create("https://api.example.com/v1/messages"),
                Map.of(
                    "Content-Type", "application/json",
                    "x-api-key", "sk-abc-42",
                    "anthropic-version", "2023-06-01"),
                Duration.ofSeconds(500)));
  }

  @Test
  void toolResultsOfOneTurnAreSentAsOneUserMessageAndBlankTurnIsLeftOut() {
    FakeHttp http = new FakeHttp(new HttpAnswer(200, "{\"content\":[]}"));
    Conversation conversation =
        new Conversation(
            "Find.",
            List.of(
                new Prompt("Which rule holds?"),
                new Turn(
                    "Opening.",
                    List.of(
                        new ToolCall("c1", "open", Map.of("id", "check#a")),
                        new ToolCall("c2", "open", Map.of("id", "check#b"))),
                    9,
                    2),
                new ToolResult("c1", "A."),
                new ToolResult("c2", "B."),
                new Turn(" ", List.of(), 0, 0),
                new Prompt("Call a tool.")),
            List.of(new ToolDefinition("open", "Prints one node.", List.of("id"))));

    new MessagesModel(http, hosted, "sk-abc-42").next(conversation, Duration.ofSeconds(500));

    assertThat(http.sent().getFirst().body())
        .isEqualTo(
            """
            {"model":"abc-small","max_tokens":4096,"system":[{"type":"text","text":"Find.","cache_control":{"type":"ephemeral"}}],"messages":[\
            {"role":"user","content":[{"type":"text","text":"Which rule holds?"}]},\
            {"role":"assistant","content":[{"type":"text","text":"Opening."},\
            {"type":"tool_use","id":"c1","name":"open","input":{"id":"check#a"}},\
            {"type":"tool_use","id":"c2","name":"open","input":{"id":"check#b"}}]},\
            {"role":"user","content":[{"type":"tool_result","tool_use_id":"c1","content":"A."},\
            {"type":"tool_result","tool_use_id":"c2","content":"B."},\
            {"type":"text","text":"Call a tool."}]}],\
            "tools":[{"name":"open","description":"Prints one node.",\
            "input_schema":{"type":"object","properties":{"id":{"type":"string"}}}}]}\
            """);
  }

  @Test
  void toolUseBlockIsReturnedAsTheRunsNextStep() {
    FakeHttp http =
        new FakeHttp(
            new HttpAnswer(
                200,
                """
                {"content":[{"type":"text","text":"Opening."},{"type":"tool_use","id":"tu_1",\
                "name":"open","input":{"id":"check#a"}}],"stop_reason":"tool_use",\
                "usage":{"input_tokens":120,"output_tokens":8}}\
                """));

    Turn turn = new MessagesModel(http, hosted, "sk-abc-42").next(asked, Duration.ofSeconds(500));

    assertThat(turn)
        .isEqualTo(
            new Turn(
                "Opening.",
                List.of(new ToolCall("tu_1", "open", Map.of("id", "check#a"))),
                120,
                8));
  }
}
