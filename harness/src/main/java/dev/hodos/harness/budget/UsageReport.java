package dev.hodos.harness.budget;

import org.jspecify.annotations.Nullable;

// One codexbar reading: the session window, the weekly window and when codexbar read them.
record UsageReport(Window session, Window weekly, @Nullable String updatedAt) {

  record Window(Percent used, @Nullable String resetsAt, @Nullable String resetDescription) {

    Percent left() {
      return Percent.integer(100).minus(used);
    }
  }
}
