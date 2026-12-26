package dev.hodos.core.org.draft;

import dev.hodos.core.nav.Conversation;
import dev.hodos.core.nav.Turn;
import dev.hodos.core.port.Model;
import java.time.Duration;
import java.util.List;

final class FakeAnswer implements Model {

  private final String text;

  FakeAnswer(String text) {
    this.text = text;
  }

  @Override
  public Turn next(Conversation conversation, Duration within) {
    return new Turn(text, List.of(), 0, 0);
  }
}
