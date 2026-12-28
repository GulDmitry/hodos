package dev.hodos.adapter.openaicompatible;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.adapter.http.FakeHttp;
import dev.hodos.adapter.http.Http;
import dev.hodos.adapter.http.HttpAnswer;
import dev.hodos.adapter.http.HttpFailure;
import dev.hodos.core.config.ModelSettings;
import dev.hodos.core.port.Conversation;
import dev.hodos.core.port.ModelException;
import dev.hodos.core.port.Prompt;
import dev.hodos.core.port.ToolCall;
import dev.hodos.core.port.ToolDefinition;
import dev.hodos.core.port.ToolResult;
import dev.hodos.core.port.Turn;
import java.net.ConnectException;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OpenAiCompatibleModelTest {

  private final ModelSettings local =
      new ModelSettings(
          "openai-compatible",
          Optional.of(URI.create("http://localhost:11434/v1/")),
          "qwen3:8b",
          true,
          Optional.empty(),
          Optional.empty(),
          Optional.empty());
  private final Conversation asked =
      new Conversation("Find.", List.of(new Prompt("Which rule holds?")), List.of());

  @Test
  void configuredEndpointAndModelAreCalledAndNoOtherHost() {
    FakeHttp http =
        new FakeHttp(new HttpAnswer(200, "{\"choices\":[{\"message\":{\"content\":\"\"}}]}"));

    new OpenAiCompatibleModel(http, local, Optional.empty()).next(asked, Duration.ofSeconds(500));

    assertThat(http.sent())
        .extracting(FakeHttp.Sent::uri, FakeHttp.Sent::headers, FakeHttp.Sent::within)
        .containsExactly(
            tuple(
                URI.create("http://localhost:11434/v1/chat/completions"),
                Map.of("Content-Type", "application/json"),
                Duration.ofSeconds(500)));
  }

  @Test
  void localModelCalledIsAskedForAtMost4096OutputTokens() {
    FakeHttp http =
        new FakeHttp(new HttpAnswer(200, "{\"choices\":[{\"message\":{\"content\":\"\"}}]}"));

    new OpenAiCompatibleModel(http, local, Optional.empty()).next(asked, Duration.ofSeconds(500));

    assertThat(http.sent().getFirst().body())
        .isEqualTo(
            """
            {"model":"qwen3:8b","max_tokens":4096,"messages":[{"role":"system","content":"Find."},\
            {"role":"user","content":"Which rule holds?"}]}\
            """);
  }

  @Test
  void conversationIsSentWithItsToolsAndEveryMessageInOrder() {
    FakeHttp http =
        new FakeHttp(new HttpAnswer(200, "{\"choices\":[{\"message\":{\"content\":\"\"}}]}"));
    Conversation conversation =
        new Conversation(
            "Find.",
            List.of(
                new Prompt("Which rule holds?"),
                new Turn("", List.of(new ToolCall("c1", "open", Map.of("id", "check#a"))), 9, 2),
                new ToolResult("c1", "A link SHALL resolve."),
                new Turn("Done.", List.of(), 0, 0)),
            List.of(new ToolDefinition("open", "Prints one node.", List.of("id"))));

    new OpenAiCompatibleModel(http, local, Optional.empty())
        .next(conversation, Duration.ofSeconds(500));

    assertThat(http.sent().getFirst().body())
        .isEqualTo(
            """
            {"model":"qwen3:8b","max_tokens":4096,"messages":[{"role":"system","content":"Find."},\
            {"role":"user","content":"Which rule holds?"},\
            {"role":"assistant","content":"","tool_calls":[{"id":"c1","type":"function",\
            "function":{"name":"open","arguments":"{\\"id\\":\\"check#a\\"}"}}]},\
            {"role":"tool","tool_call_id":"c1","content":"A link SHALL resolve."},\
            {"role":"assistant","content":"Done."}],\
            "tools":[{"type":"function","function":{"name":"open","description":"Prints one node.",\
            "parameters":{"type":"object","properties":{"id":{"type":"string"}}}}}]}\
            """);
  }

  @Test
  void toolCallAnswerIsReturnedAsTheRunsNextStep() {
    FakeHttp http =
        new FakeHttp(
            new HttpAnswer(
                200,
                """
                {"choices":[{"message":{"role":"assistant","content":"Opening.","tool_calls":[{"id":"call_1",\
                "type":"function","function":{"name":"open","arguments":"{\\"id\\":\\"check#a\\",\
                \\"continue\\":2}"}}]}}],"usage":{"prompt_tokens":120,"completion_tokens":8}}\
                """));

    Turn turn =
        new OpenAiCompatibleModel(http, local, Optional.empty())
            .next(asked, Duration.ofSeconds(500));

    assertThat(turn)
        .isEqualTo(
            new Turn(
                "Opening.",
                List.of(new ToolCall("call_1", "open", Map.of("id", "check#a", "continue", "2"))),
                120,
                8));
  }

  @Test
  void keyIsSentAsBearerToken() {
    FakeHttp http =
        new FakeHttp(new HttpAnswer(200, "{\"choices\":[{\"message\":{\"content\":\"\"}}]}"));

    new OpenAiCompatibleModel(http, local, Optional.of("sk-abc-42"))
        .next(asked, Duration.ofSeconds(500));

    assertThat(http.sent().getFirst().headers()).containsEntry("Authorization", "Bearer sk-abc-42");
  }

  @Test
  void status500FailsNamingTheStatusAndNoMessageHoldsTheKey() {
    FakeHttp http = new FakeHttp(new HttpAnswer(500, "{\"error\":\"key sk-abc-42 refused\"}"));
    OpenAiCompatibleModel model = new OpenAiCompatibleModel(http, local, Optional.of("sk-abc-42"));

    assertThatThrownBy(() -> model.next(asked, Duration.ofSeconds(500)))
        .isInstanceOf(ModelException.class)
        .hasMessage(
            "the endpoint `http://localhost:11434/v1/chat/completions` answered 500:"
                + " {\"error\":\"key <key> refused\"}");
  }

  @Test
  void endpointGivingNoAnswerFailsNamingTheEndpointAndTheCause() {
    Http refused =
        (_, _, _, _) -> {
          throw new HttpFailure("Connection refused", new ConnectException());
        };
    OpenAiCompatibleModel model = new OpenAiCompatibleModel(refused, local, Optional.empty());

    assertThatThrownBy(() -> model.next(asked, Duration.ofSeconds(500)))
        .isInstanceOf(ModelException.class)
        .hasMessage(
            "the endpoint `http://localhost:11434/v1/chat/completions` gave no answer:"
                + " Connection refused");
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "<html> | answered no JSON",
        "{\"choices\":[]} | answered no choice",
        "{\"choices\":[{\"message\":{\"tool_calls\":[{\"id\":\"c\",\"function\":{\"name\":\"open\","
            + "\"arguments\":\"[1]\"}}]}}]} | gave the tool call `c` arguments that are no JSON"
            + " object"
      })
  void answerThatIsNoTurnFailsNamingWhy(String body, String reason) {
    OpenAiCompatibleModel model =
        new OpenAiCompatibleModel(new FakeHttp(new HttpAnswer(200, body)), local, Optional.empty());

    assertThatThrownBy(() -> model.next(asked, Duration.ofSeconds(500)))
        .isInstanceOf(ModelException.class)
        .hasMessage("the endpoint `http://localhost:11434/v1/chat/completions` " + reason);
  }
}
