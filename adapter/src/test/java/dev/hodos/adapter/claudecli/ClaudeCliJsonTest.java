package dev.hodos.adapter.claudecli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.port.Conversation;
import dev.hodos.core.port.Prompt;
import dev.hodos.core.port.ToolCall;
import dev.hodos.core.port.ToolDefinition;
import dev.hodos.core.port.Turn;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ClaudeCliJsonTest {

  private final ClaudeCliJson json = new ClaudeCliJson();

  private final Conversation opening =
      new Conversation(
          "Find the requirements.",
          List.of(new Prompt("Fix the links.")),
          List.of(
              new ToolDefinition("open", "Opens a link.", List.of("link")),
              new ToolDefinition("answer", "Ends the run.", List.of("ids"), List.of("ids"))));

  @Test
  void schemaAnswerListingTwoIdsIsOneArgumentOfTwoLines() {
    Turn turn =
        json.turn(
                "{\"is_error\":false,\"structured_output\":"
                    + "{\"tool\":\"answer\",\"ids\":[\"links-1\",\"links-2\"]}}",
                opening)
            .orElseThrow();

    assertThat(turn.calls())
        .containsExactly(new ToolCall("call-1", "answer", Map.of("ids", "links-1\nlinks-2")));
  }

  @Test
  void systemPromptSaysTheListedToolsAreNotSessionToolsAndAreCalledThroughTheToolField() {
    assertThat(json.system(opening))
        .isEqualTo(
            "Find the requirements.\n"
                + "Reply with the JSON object alone, no prose; a tool call names one tool.\n"
                + "The tools below are not session tools and cannot be called as such: the only"
                + " reply is the JSON object, its `tool` field naming one of them and its other"
                + " fields their params; the next message holds its result.\n"
                + "tool=open params=link desc=Opens a link.\n"
                + "tool=answer params=ids desc=Ends the run.");
  }

  @Test
  void conversationWithoutToolsGetsNoNoticeAboutTools() {
    assertThat(json.system(new Conversation("Judge.", List.of(new Prompt("A and B.")), List.of())))
        .doesNotContain("not session tools");
  }

  @Test
  void turnsWithoutCallsAreSentAsYouLinesAndBlankOnesAreLeftOut() {
    assertThat(
            json.prompt(
                new Conversation(
                    "Judge.",
                    List.of(
                        new Prompt("A and B."),
                        new Turn("  ", List.of(), 0, 0),
                        new Turn("B is better.", List.of(), 0, 0),
                        new Prompt("Why?")),
                    List.of())))
        .isEqualTo("task: A and B.\nyou: B is better.\ntask: Why?");
  }
}
