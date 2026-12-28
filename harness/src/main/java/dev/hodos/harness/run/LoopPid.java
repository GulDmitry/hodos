package dev.hodos.harness.run;

import dev.hodos.harness.state.StateDir;

// The launcher's pid, which it writes: caffeinate follows it and the session runs below it.
final class LoopPid {

  private LoopPid() {}

  static long of(StateDir state) {
    return state
        .read("pid")
        .filter(pid -> pid.matches("\\d{1,10}"))
        .map(Long::parseLong)
        .orElseGet(() -> ProcessHandle.current().pid());
  }
}
