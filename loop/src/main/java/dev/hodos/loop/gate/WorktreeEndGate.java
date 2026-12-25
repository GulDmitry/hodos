package dev.hodos.loop.gate;

import dev.hodos.loop.seam.EndGate;
import dev.hodos.loop.verb.Context;

public final class WorktreeEndGate implements EndGate {

  private final Context context;

  public WorktreeEndGate(Context context) {
    this.context = context;
  }

  @Override
  public int run() {
    return context.terminal().notBuilt("end gate");
  }
}
