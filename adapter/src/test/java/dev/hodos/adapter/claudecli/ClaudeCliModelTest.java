package dev.hodos.adapter.claudecli;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.port.Conversation;
import dev.hodos.core.port.ModelException;
import dev.hodos.core.port.Prompt;
import dev.hodos.core.port.ToolCall;
import dev.hodos.core.port.ToolDefinition;
import dev.hodos.core.port.ToolResult;
import dev.hodos.core.port.Turn;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.InstantSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ClaudeCliModelTest {

  private final Conversation opening =
      new Conversation(
          "Find the requirements.",
          List.of(
              new Prompt("Fix the links."),
              new Turn("", List.of(new ToolCall("call-1", "open", Map.of("link", "a.md"))), 0, 0),
              new ToolResult("call-1", "# A")),
          List.of(
              new ToolDefinition("open", "Opens a link.", List.of("link")),
              new ToolDefinition("answer", "Ends the run.", List.of("ids"), List.of("ids"))));

  @TempDir private Path folder;

  @Test
  void schemaAnswerNamingOneToolIsTheRunsNextStepWithFreshCacheWrittenAndCacheReadTokensApart()
      throws IOException {
    FakeClaude fake = new FakeClaude(folder);

    Turn turn =
        new ClaudeCliModel(
                fake.settings(
                    fake.answering(
                        "{\"is_error\":false,"
                            + "\"structured_output\":{\"tool\":\"answer\",\"ids\":\"links-1\"},"
                            + "\"usage\":{\"input_tokens\":2,\"cache_creation_input_tokens\":1000,"
                            + "\"cache_read_input_tokens\":500,\"output_tokens\":40}}",
                        0,
                        0)),
                List.of(),
                InstantSource.system())
            .next(opening, Duration.ofSeconds(20));

    assertThat(turn)
        .isEqualTo(
            new Turn(
                "",
                List.of(new ToolCall("call-2", "answer", Map.of("ids", "links-1"))),
                2,
                40,
                1000,
                500));
  }

  @Test
  void schemaAnswerListingTwoIdsIsOneArgumentOfTwoLines() throws IOException {
    FakeClaude fake = new FakeClaude(folder);

    Turn turn =
        new ClaudeCliModel(
                fake.settings(
                    fake.answering(
                        "{\"is_error\":false,\"structured_output\":"
                            + "{\"tool\":\"answer\",\"ids\":[\"links-1\",\"links-2\"]}}",
                        0,
                        0)),
                List.of(),
                InstantSource.system())
            .next(opening, Duration.ofSeconds(20));

    assertThat(turn.calls().getFirst().arguments()).containsEntry("ids", "links-1\nlinks-2");
  }

  @Test
  void everyCallIsOneToolLessPrintCallOfTheConfiguredModelAnsweringItsSchemaWithNoMcpServer()
      throws IOException {
    FakeClaude fake = new FakeClaude(folder);

    new ClaudeCliModel(
            fake.settings(fake.answering("{\"result\":\"{\\\"tool\\\":\\\"open\\\"}\"}", 0, 0)),
            List.of(),
            InstantSource.system())
        .next(opening, Duration.ofSeconds(20));

    assertThat(fake.arguments())
        .containsSubsequence("-p", "--model", "claude-abc")
        .containsSubsequence(
            "--json-schema",
            "{\"type\":\"object\",\"properties\":{\"tool\":{\"type\":\"string\",\"description\":"
                + "\"of open, answer\"},\"link\":{\"type\":\"string\",\"description\":\"of open\"},"
                + "\"ids\":{\"type\":\"array\",\"items\":{\"type\":\"string\"},"
                + "\"description\":\"of answer\"}},"
                + "\"required\":[\"tool\"],"
                + "\"additionalProperties\":false}")
        .containsSubsequence("--tools", "", "--permission-mode", "dontAsk")
        .containsSubsequence("--strict-mcp-config", "--mcp-config", "{\"mcpServers\":{}}");
  }

  @Test
  void conversationIsSentAsLabelledLinesAndTheToolsAsKeyValueLinesOfTheSystemPrompt()
      throws IOException {
    FakeClaude fake = new FakeClaude(folder);

    new ClaudeCliModel(
            fake.settings(fake.answering("{\"result\":\"{\\\"tool\\\":\\\"open\\\"}\"}", 0, 0)),
            List.of(),
            InstantSource.system())
        .next(opening, Duration.ofSeconds(20));

    assertThat(fake.read("stdin"))
        .isEqualTo("task: Fix the links.\nyou: tool=open link=a.md\nresult: # A");
    assertThat(fake.arguments())
        .containsSubsequence(
            "--system-prompt",
            "Find the requirements.",
            "Reply with the JSON object alone, no prose; a tool call names one tool.",
            "tool=open params=link desc=Opens a link.",
            "tool=answer params=ids desc=Ends the run.");
  }

  @Test
  void systemPromptSaysTheListedToolsAreNotSessionToolsAndAreCalledThroughTheToolField()
      throws IOException {
    FakeClaude fake = new FakeClaude(folder);

    new ClaudeCliModel(
            fake.settings(fake.answering("{\"result\":\"{\\\"tool\\\":\\\"open\\\"}\"}", 0, 0)),
            List.of(),
            InstantSource.system())
        .next(opening, Duration.ofSeconds(20));

    assertThat(fake.arguments())
        .containsSubsequence(
            "--system-prompt",
            "Find the requirements.",
            "The tools below are not session tools and cannot be called as such: the only reply is"
                + " the JSON object, its `tool` field naming one of them and its other fields"
                + " their params; the next message holds its result.",
            "tool=open params=link desc=Opens a link.");
  }

  @Test
  void conversationWithoutToolsGetsNoNoticeAboutTools() throws IOException {
    FakeClaude fake = new FakeClaude(folder);

    new ClaudeCliModel(
            fake.settings(fake.answering("{\"structured_output\":{\"text\":\"same\"}}", 0, 0)),
            List.of(),
            InstantSource.system())
        .next(
            new Conversation("Judge.", List.of(new Prompt("A and B.")), List.of()),
            Duration.ofSeconds(20));

    assertThat(String.join("\n", fake.arguments())).doesNotContain("not session tools");
  }

  @Test
  void conversationWithoutToolsReturnsTheTextItsSchemaAsksFor() throws IOException {
    FakeClaude fake = new FakeClaude(folder);

    Turn turn =
        new ClaudeCliModel(
                fake.settings(fake.answering("{\"structured_output\":{\"text\":\"same\"}}", 0, 0)),
                List.of(),
                InstantSource.system())
            .next(
                new Conversation("Judge.", List.of(new Prompt("A and B.")), List.of()),
                Duration.ofSeconds(20));

    assertThat(turn).isEqualTo(new Turn("same", List.of(), 0, 0));
  }

  @Test
  void keychainValueReachesOnlyTheChildEnvironmentAndNoFailureMessage() throws IOException {
    FakeClaude fake = new FakeClaude(folder);
    ClaudeCliModel model =
        new ClaudeCliModel(
            fake.settings(
                fake.answering(
                    "{\"is_error\":true,\"subtype\":\"error\",\"result\":\"refused tok-abc-42\"}",
                    1,
                    0)),
            List.of(fake.printing("tok-abc-42").toString()),
            InstantSource.system());

    assertThatThrownBy(() -> model.next(opening, Duration.ofSeconds(20)))
        .isInstanceOf(ModelException.class)
        .hasMessageContaining("exited 1")
        .hasMessageNotContaining("tok-abc-42");
    assertThat(fake.read("env")).isEqualTo("token=tok-abc-42 cap=4096");
  }

  @Test
  void proseWithoutTheObjectItsSchemaAsksForFailsNamingTheCli() throws IOException {
    FakeClaude fake = new FakeClaude(folder);
    Path claude = fake.answering("{\"is_error\":false,\"result\":\"I would open a.md.\"}", 0, 0);
    ClaudeCliModel model =
        new ClaudeCliModel(fake.settings(claude), List.of(), InstantSource.system());

    assertThatThrownBy(() -> model.next(opening, Duration.ofSeconds(20)))
        .isInstanceOf(ModelException.class)
        .hasMessageStartingWith(
            "the Claude CLI `" + claude + "` answered no object its schema asks for");
  }

  @Test
  void turnsWithoutCallsAreSentAsYouLinesAndBlankOnesAreLeftOut() throws IOException {
    FakeClaude fake = new FakeClaude(folder);

    new ClaudeCliModel(
            fake.settings(fake.answering("{\"structured_output\":{\"text\":\"same\"}}", 0, 0)),
            List.of(),
            InstantSource.system())
        .next(
            new Conversation(
                "Judge.",
                List.of(
                    new Prompt("A and B."),
                    new Turn("  ", List.of(), 0, 0),
                    new Turn("B is better.", List.of(), 0, 0),
                    new Prompt("Why?")),
                List.of()),
            Duration.ofSeconds(20));

    assertThat(fake.read("stdin")).isEqualTo("task: A and B.\nyou: B is better.\ntask: Why?");
  }

  @Test
  void failedCallNamesItsExitAndWhatTheCliReportedWithoutTheToken() throws IOException {
    FakeClaude fake = new FakeClaude(folder);
    ClaudeCliModel model =
        new ClaudeCliModel(
            fake.settings(
                fake.answering(
                    "{\"is_error\":true,\"subtype\":\"error\",\"result\":\"overloaded\"}", 1, 0)),
            List.of(),
            InstantSource.system());

    assertThatThrownBy(() -> model.next(opening, Duration.ofSeconds(20)))
        .isInstanceOf(ModelException.class)
        .hasMessageEndingWith("exited 1: error overloaded");
  }

  @Test
  void lookupLeavesNoFileWithTheSecretInTheTemporaryFolder() throws IOException {
    FakeClaude fake = new FakeClaude(folder);
    Path temporary = Path.of(System.getProperty("java.io.tmpdir"));
    String secret = "tok-" + UUID.randomUUID();
    ClaudeCliModel model =
        new ClaudeCliModel(
            fake.settings(fake.answering("{\"structured_output\":{\"text\":\"same\"}}", 0, 0)),
            List.of(fake.watching(secret, temporary).toString()),
            InstantSource.system());

    model.next(
        new Conversation("Judge.", List.of(new Prompt("A and B.")), List.of()),
        Duration.ofSeconds(20));

    assertThat(fake.read("seen")).isEmpty();
  }

  @Nested
  class Limits {

    @TempDir private Path folder;

    @Test
    void callPastTheTimeLeftFailsNamingTheLimit() throws IOException {
      FakeClaude fake = new FakeClaude(folder);
      ClaudeCliModel model =
          new ClaudeCliModel(
              fake.settings(fake.answering("{}", 0, 5)), List.of(), InstantSource.system());

      assertThatThrownBy(() -> model.next(opening, Duration.ofSeconds(1)))
          .isInstanceOf(ModelException.class)
          .hasMessageEndingWith("gave no answer within 1 s");
    }

    @Test
    void callGetsTheTimeTheLookupLeftAndNoTimeLeftMeansNoCall() throws IOException {
      FakeClaude fake = new FakeClaude(folder);
      Instant start = Instant.parse("2026-01-01T00:00:00Z");
      List<Instant> ticks = new ArrayList<>(List.of(start, start.plusSeconds(20)));
      ClaudeCliModel model =
          new ClaudeCliModel(
              fake.settings(fake.answering("{}", 0, 0)),
              List.of(fake.printing("tok-abc-42").toString()),
              ticks::removeFirst);

      assertThatThrownBy(() -> model.next(opening, Duration.ofSeconds(20)))
          .isInstanceOf(ModelException.class)
          .hasMessageEndingWith("gave no answer within 20 s");
      assertThat(folder.resolve("args")).doesNotExist();
    }
  }
}
