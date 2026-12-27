package dev.hodos.check;

import dev.hodos.core.port.Conversation;
import dev.hodos.core.port.Message;
import dev.hodos.core.port.Model;
import dev.hodos.core.port.Prompt;
import dev.hodos.core.port.Turn;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

final class FakeModel implements Model {

  private final Deque<String> answers;
  private final List<String> asked = new ArrayList<>();

  FakeModel(String... answers) {
    this.answers = new ArrayDeque<>(List.of(answers));
  }

  @Override
  public Turn next(Conversation conversation, Duration within) {
    Message first = conversation.messages().getFirst();
    asked.add(first instanceof Prompt prompt ? prompt.text() : "");
    return new Turn(answers.removeFirst(), List.of(), 0, 0);
  }

  List<String> asked() {
    return List.copyOf(asked);
  }
}
