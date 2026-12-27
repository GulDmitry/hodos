package dev.hodos.harness.gate;

import dev.hodos.harness.verb.Context;

// The suites of `merge.suites`, run in the repository after the last pick.
final class MergeChecks {

  private final Context context;

  MergeChecks(Context context) {
    this.context = context;
  }

  int run() {
    return new Suites(context)
        .run("Merge compile", context.repository(), context.config().mergeSuites());
  }
}
