package dev.hodos.harness.session;

// What the HAND-OFF RULE's numbers say: now only when growth passed the pace's mark, no agent runs
// and the tree is clean; whether the next message builds on the last piece stays the session's.
record HandoffVerdict(boolean now, String reason) {

  static HandoffVerdict of(long grown, long handoffAt, int agents, boolean dirty) {
    if (agents > 0) {
      return new HandoffVerdict(false, "agent");
    }
    if (dirty) {
      return new HandoffVerdict(false, "dirty");
    }
    if (grown > handoffAt) {
      return new HandoffVerdict(true, "grown");
    }
    return new HandoffVerdict(false, "below");
  }

  String field() {
    return "handoff=" + (now ? "now" : "stay") + " reason=" + reason;
  }
}
