package dev.hodos.harness.session;

import java.time.Instant;
import java.util.Optional;
import java.util.OptionalLong;

// One transcript line as the loop reads it: who spoke, when, the context it cost, a message
// queued during a turn, an API error's text.
record Event(
    String type,
    Optional<Instant> time,
    Turn turn,
    OptionalLong contextTokens,
    Optional<String> queued,
    Optional<String> apiError) {

  boolean owner() {
    return turn == Turn.OWNER || turn == Turn.HUMAN;
  }

  boolean replied() {
    return turn == Turn.REPLY || turn == Turn.ASK;
  }

  enum Turn {
    NONE,
    OWNER,
    HUMAN,
    REPLY,
    ASK
  }
}
