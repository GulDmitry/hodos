package dev.hodos.harness.launch;

import dev.hodos.harness.seam.ContextLoad;
import java.util.Optional;

// An agent launch fits while a slot is free and the session's context, with every running agent's
// cost and the new one's, stays under the pace's limit.
public final class LaunchAllowance {

  // Mean main-context growth from an agent's launch turn to the turn after its notification: n=320,
  // sd 32.6K, measured 2026-11-24.
  static final long AGENT_COST = 33_000;

  public int free(ContextLoad load, int spawned, int slots) {
    return Math.max(0, slots - load.running() - spawned);
  }

  public Optional<String> refusal(ContextLoad load, int spawned, int slots, Pace pace) {
    if (free(load, spawned, slots) > 0
        && load.grown() + (load.running() + 1) * AGENT_COST < pace.launchLimit()) {
      return Optional.empty();
    }
    return Optional.of(
        ("hodos-loop --may-launch: refused, grown=%d running=%d spawned=%d r=%d L=%d:"
                + " let the running agents return, then hand off.")
            .formatted(load.grown(), load.running(), spawned, AGENT_COST, pace.launchLimit()));
  }
}
