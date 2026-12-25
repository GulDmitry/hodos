package dev.hodos.harness.port;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public interface Agent {
  int session(String sessionId, List<String> flags, String prompt);

  long headless(Path directory, List<String> flags, String prompt, Path report);

  Optional<Path> transcript(String sessionId);
}
