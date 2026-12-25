package dev.hodos.loop.process;

import dev.hodos.loop.seam.RunningWork;
import dev.hodos.loop.verb.Context;
import java.util.List;

public final class RunningBuilds implements RunningWork {

  private final Context context;

  public RunningBuilds(Context context) {
    this.context = context;
  }

  @Override
  public List<String> running() {
    context.terminal().notBuilt("running work");
    return List.of();
  }
}
