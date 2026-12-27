package dev.hodos.harness.wiring;

import java.util.List;

// The harness/loop.properties a loop reads, with every key it needs.
public final class TestSettingsBuilder {

  public String build() {
    return String.join(
            "\n",
            List.of(
                "task.prefix=ABC",
                "branch=release",
                "gate.end.suites=gate --rerun-tasks",
                "gate.commit.suites=gate",
                "merge.suites=compileJava compileTestJava -q",
                "session.flags=--permission-mode auto"))
        + "\n";
  }
}
