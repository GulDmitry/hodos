package dev.hodos.loop.agent;

import dev.hodos.loop.seam.Agents;
import dev.hodos.loop.verb.Context;
import java.util.List;

public final class AgentRegistry implements Agents {

  private final Context context;

  public AgentRegistry(Context context) {
    this.context = context;
  }

  @Override
  public List<String> live() {
    context.terminal().notBuilt("agents");
    return List.of();
  }
}
