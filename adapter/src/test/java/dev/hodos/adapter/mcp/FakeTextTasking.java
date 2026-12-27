package dev.hodos.adapter.mcp;

import dev.hodos.core.page.Answer;
import dev.hodos.core.port.Tasking;
import java.util.List;
import java.util.Optional;

final class FakeTextTasking implements Tasking {

  private final String text;

  FakeTextTasking(String text) {
    this.text = text;
  }

  @Override
  public Answer tasks(Optional<String> continued) {
    return Answer.of(text);
  }

  @Override
  public Answer task(List<String> ids, Optional<String> continued) {
    return Answer.of(text);
  }
}
