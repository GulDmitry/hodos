package dev.hodos.harness.launch;

import dev.hodos.harness.state.StateDir;

// local/loop/pace; balanced when absent or unknown.
public final class PaceFile {

  private static final String NAME = "pace";

  private final StateDir state;

  public PaceFile(StateDir state) {
    this.state = state;
  }

  public Pace read() {
    return state.read(NAME).flatMap(Pace::named).orElse(Pace.BALANCED);
  }

  public void write(Pace pace) {
    state.write(NAME, pace.word() + "\n");
  }
}
