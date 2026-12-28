package dev.hodos.harness.session;

import dev.hodos.harness.seam.ContextLoad;
import dev.hodos.harness.seam.SessionLoad;
import dev.hodos.harness.verb.Context;
import java.util.List;
import java.util.Optional;

public final class LoopSessionLoad implements SessionLoad {

  private final Context context;

  public LoopSessionLoad(Context context) {
    this.context = context;
  }

  @Override
  public Optional<ContextLoad> load() {
    return context
        .state()
        .read("session")
        .filter(id -> !id.isEmpty())
        .flatMap(id -> context.ports().agent().transcript(id))
        .map(LoopSession::lines)
        .map(LoopSessionLoad::measured);
  }

  private static ContextLoad measured(List<String> lines) {
    return new ContextLoad(Transcript.of(lines).grown(), new AgentTraffic().running(lines));
  }
}
