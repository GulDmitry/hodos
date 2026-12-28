package dev.hodos.adapter.mcp;

import dev.hodos.core.page.Answer;
import dev.hodos.core.port.Tasking;
import java.util.List;
import java.util.Optional;

final class FakeContinuedTasking implements Tasking {

  @Override
  public Answer tasks(Optional<String> continued) {
    return Answer.of("tasks " + continued + "\n");
  }

  @Override
  public Answer task(List<String> ids, Optional<String> continued) {
    return Answer.of("task " + continued + "\n");
  }
}
