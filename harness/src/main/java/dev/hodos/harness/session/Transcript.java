package dev.hodos.harness.session;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// The loop session's transcript, read for what the loop decides on: its context, the owner's late
// messages, a limit refusal, and whether the owner may still answer a question.
public final class Transcript {

  // A question asked to the owner holds the hand-off this long after its answer began.
  private static final Duration ANSWER_WINDOW = Duration.ofMinutes(10);

  private final List<Event> events;

  private Transcript(List<Event> events) {
    this.events = List.copyOf(events);
  }

  public static Transcript of(List<String> lines) {
    TranscriptLine line = new TranscriptLine();
    return new Transcript(lines.stream().map(line::read).flatMap(Optional::stream).toList());
  }

  // The first turn alone carries the session's whole opening context, so only the growth since
  // it says how much work the session holds.
  public long grown() {
    return context() - base();
  }

  public String contextLine() {
    return "context=" + context() + " grown=" + grown() + " idle_min=" + idleMinutes();
  }

  public String lateMessages() {
    Instant turn = Instant.MIN;
    for (Event event : events) {
      if (event.owner() && event.time().isPresent()) {
        turn = event.time().get();
      }
    }
    List<String> late = new ArrayList<>();
    for (Event event : events) {
      if (event.queued().isPresent()
          && !TranscriptLine.notice(event.queued().get())
          && event.time().filter(turn::isBefore).isPresent()) {
        late.add("[" + (late.size() + 1) + "] " + event.queued().get());
      }
    }
    return late.isEmpty()
        ? ""
        : " Owner messages that reached the last session during its final turn, possibly"
            + " unanswered:\n"
            + String.join("\n", late);
  }

  public Optional<String> limitRefusal() {
    return events.stream()
        .filter(event -> event.type().equals("assistant"))
        .reduce((first, second) -> second)
        .flatMap(Event::apiError)
        .filter(Transcript::limit);
  }

  // Minutes the hand-off waits: the newest owner turn drew a question, and its answer began less
  // than the window ago.
  public long answerWaitMinutes(Instant now) {
    Optional<Instant> answeredAt = Optional.empty();
    boolean human = false;
    boolean asked = false;
    for (Event event : events) {
      if (event.turn() == Event.Turn.HUMAN) {
        human = true;
        answeredAt = Optional.empty();
        asked = false;
      }
      if (human && event.replied() && answeredAt.isEmpty()) {
        answeredAt = event.time();
      }
      asked |= human && event.turn() == Event.Turn.ASK;
    }
    if (!asked || answeredAt.isEmpty()) {
      return 0;
    }
    Duration left = ANSWER_WINDOW.minus(Duration.between(answeredAt.get(), now));
    return left.isNegative() ? 0 : Math.ceilDiv(left.toSeconds(), 60);
  }

  private static boolean limit(String text) {
    return text.startsWith("You've hit your")
        || text.contains("extra usage")
        || text.contains("credit balance");
  }

  private long context() {
    return events.stream()
        .filter(event -> event.contextTokens().isPresent())
        .reduce((first, second) -> second)
        .map(event -> event.contextTokens().getAsLong())
        .orElse(0L);
  }

  private long base() {
    return events.stream()
        .filter(event -> event.contextTokens().isPresent())
        .mapToLong(event -> event.contextTokens().getAsLong())
        .min()
        .orElse(0L);
  }

  private long idleMinutes() {
    Optional<Instant> last = Optional.empty();
    Optional<Instant> before = Optional.empty();
    Optional<Instant> ownerAt = Optional.empty();
    for (Event event : events) {
      if (event.time().isEmpty()) {
        continue;
      }
      if (event.owner()) {
        ownerAt = event.time();
        before = last;
      }
      if (event.type().equals("assistant") || event.type().equals("user")) {
        last = event.time();
      }
    }
    if (before.isEmpty() || ownerAt.isEmpty()) {
      return 0;
    }
    return Math.max(0, Duration.between(before.get(), ownerAt.get()).toMinutes());
  }
}
