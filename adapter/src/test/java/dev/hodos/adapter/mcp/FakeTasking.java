package dev.hodos.adapter.mcp;

import dev.hodos.core.index.Answer;
import java.util.List;
import java.util.Optional;

final class FakeTasking implements Tasking {

  @Override
  public Answer tasks(Optional<String> continued) {
    return Answer.of("shop#requirement:a · A · write\n");
  }

  @Override
  public Answer task(List<String> ids, Optional<String> continued) {
    return Answer.of("cards " + String.join(",", ids) + "\n");
  }
}
