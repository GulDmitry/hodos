package dev.hodos.harness.session;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class TranscriptTest {

  @Test
  void whenOneTranscriptIsReadThenContextGrownAndIdleMinutesBeforeTheNewestOwnerMessageAreGiven() {
    Transcript transcript =
        Transcript.of(
            """
            {"type":"user","timestamp":"2026-01-05T08:00:00Z","message":{"content":"start"}}
            {"type":"assistant","timestamp":"2026-01-05T08:01:00Z","message":{"content":[{"type":"text","text":"on it"}],"usage":{"input_tokens":10,"cache_read_input_tokens":60000,"cache_creation_input_tokens":0}}}
            not json
            {"type":"assistant","timestamp":"2026-01-05T08:10:00Z","message":{"content":[{"type":"text","text":"done"}],"usage":{"input_tokens":10,"cache_read_input_tokens":90000,"cache_creation_input_tokens":5000}}}
            {"type":"user","timestamp":"2026-01-05T09:25:00Z","message":{"content":"next piece"}}
            """
                .lines()
                .toList());

    assertThat(transcript.contextLine()).isEqualTo("context=95010 grown=35000 idle_min=75");
  }

  @Test
  void whenOwnerMessagesArrivedDuringTheLastTurnThenTheyAreTheLateMessages() {
    Transcript transcript =
        Transcript.of(
            """
            {"type":"queue-operation","operation":"enqueue","timestamp":"2026-01-05T07:59:00Z","content":"answered already"}
            {"type":"user","timestamp":"2026-01-05T08:00:00Z","message":{"content":"build it"}}
            {"type":"queue-operation","operation":"enqueue","timestamp":"2026-01-05T08:05:00Z","content":"also the docs"}
            {"type":"queue-operation","operation":"enqueue","timestamp":"2026-01-05T08:06:00Z","content":"<task-notification>agent done"}
            """
                .lines()
                .toList());

    assertThat(transcript.lateMessages())
        .endsWith("possibly unanswered:\n[1] also the docs")
        .doesNotContain("answered already", "agent done");
  }

  @Test
  void whenTheLastTurnIsTheLimitRefusalThenItsTextIsReturned() {
    Transcript transcript =
        Transcript.of(
            """
            {"type":"assistant","timestamp":"2026-01-05T08:01:00Z","message":{"content":[{"type":"text","text":"working"}]}}
            {"type":"assistant","timestamp":"2026-01-05T08:02:00Z","isApiErrorMessage":true,"message":{"content":[{"type":"text","text":"You've hit your limit · resets 3pm"}]}}
            """
                .lines()
                .toList());

    assertThat(transcript.limitRefusal()).contains("You've hit your limit · resets 3pm");
  }

  @Test
  void
      whenTheOwnersMessageDrewOneQuestionAnsweredMinutesAgoThenTheHandoffWaitsTheRestOfTenMinutes() {
    Transcript transcript =
        Transcript.of(
            """
            {"type":"user","timestamp":"2026-01-05T08:00:00Z","message":{"content":"plan it"}}
            {"type":"assistant","timestamp":"2026-01-05T08:01:00Z","message":{"content":[{"type":"text","text":"Split it in two?"}]}}
            """
                .lines()
                .toList());

    assertThat(transcript.answerWaitMinutes(Instant.parse("2026-01-05T08:04:30Z"))).isEqualTo(7);
  }
}
