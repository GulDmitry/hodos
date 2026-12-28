package dev.hodos.adapter.anthropic;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.http.FakeHttp;
import dev.hodos.adapter.http.HttpAnswer;
import dev.hodos.adapter.http.ModelEndpoint;
import dev.hodos.core.port.Conversation;
import dev.hodos.core.port.Prompt;
import dev.hodos.core.port.ToolDefinition;
import dev.hodos.core.port.Turn;
import java.net.URI;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class MessagesJsonTest {

  @Test
  void whenTheConversationHasTheSystemPromptAndToolsThenTheLastStableBlockIsMarkedCacheable() {
    Conversation conversation =
        new Conversation(
            "Find.",
            List.of(new Prompt("Which rule holds?")),
            List.of(new ToolDefinition("open", "Prints one node.", List.of("id"))));

    String body = new MessagesJson().request("abc-small", conversation);

    assertThat(body)
        .contains(
            "\"system\":[{\"type\":\"text\",\"text\":\"Find.\","
                + "\"cache_control\":{\"type\":\"ephemeral\"}}]")
        .containsOnlyOnce("cache_control");
  }

  @Test
  void whenTheAnswerNamesCachedTokensThenTheTurnCountsThemApartFromInput() {
    String answer =
        "{\"content\":[],\"usage\":{\"input_tokens\":7,\"output_tokens\":3,"
            + "\"cache_creation_input_tokens\":500,\"cache_read_input_tokens\":900}}";

    Turn turn =
        new MessagesJson()
            .turn(
                answer,
                new ModelEndpoint(
                    new FakeHttp(new HttpAnswer(200, "{}")),
                    URI.create("https://a.example/v1"),
                    Optional.of("k")));

    assertThat(
            List.of(turn.inputTokens(), turn.outputTokens(), turn.cacheWritten(), turn.cacheRead()))
        .containsExactly(7, 3, 500, 900);
  }
}
