package dev.hodos.adapter.mcp;

import dev.hodos.core.index.Answer;
import java.util.List;
import java.util.Optional;

public interface Tasking {

  Answer tasks(Optional<String> continued);

  Answer task(List<String> ids, Optional<String> continued);
}
