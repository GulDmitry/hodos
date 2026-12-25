package dev.hodos.harness.seam;

import java.util.Optional;

// Empty outside a loop session: no transcript, so nothing to measure.
public interface SessionLoad {
  Optional<ContextLoad> load();
}
