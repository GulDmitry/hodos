package dev.hodos.harness.fake;

import dev.hodos.harness.port.Agent;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class FakeAgent implements Agent {

  private final Map<String, Path> transcripts;
  private final List<String> prompts = new ArrayList<>();

  public FakeAgent(Map<String, Path> transcripts) {
    this.transcripts = Map.copyOf(transcripts);
  }

  public List<String> prompts() {
    return List.copyOf(prompts);
  }

  @Override
  public int session(String sessionId, List<String> flags, String prompt) {
    prompts.add(prompt);
    return 0;
  }

  @Override
  public long headless(Path directory, List<String> flags, String prompt, Path report) {
    prompts.add(prompt);
    return prompts.size();
  }

  @Override
  public Optional<Path> transcript(String sessionId) {
    return Optional.ofNullable(transcripts.get(sessionId));
  }
}
