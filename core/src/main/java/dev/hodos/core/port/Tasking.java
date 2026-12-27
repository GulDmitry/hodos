package dev.hodos.core.port;

import dev.hodos.core.page.Answer;
import java.util.List;
import java.util.Optional;

public interface Tasking {

  Answer tasks(Optional<String> continued);

  Answer task(List<String> ids, Optional<String> continued);
}
