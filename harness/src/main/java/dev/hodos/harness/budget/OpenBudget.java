package dev.hodos.harness.budget;

import org.jspecify.annotations.Nullable;

// The open budget: points of the weekly limit from a baseline read when it opened. An until budget
// stops at a weekly floor instead of a spent sum; endsAt is the weekly reset it ends at; a refused
// one ignores the percentages until the refusal mark stands.
record OpenBudget(
    Percent baseline,
    Percent points,
    boolean until,
    @Nullable String endsAt,
    @Nullable String resetsAt,
    @Nullable String since,
    boolean refused) {

  OpenBudget raisedBy(Percent more) {
    return new OpenBudget(baseline, points.plus(more), until, endsAt, resetsAt, since, refused);
  }
}
