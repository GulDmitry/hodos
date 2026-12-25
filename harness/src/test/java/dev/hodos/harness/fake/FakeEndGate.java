package dev.hodos.harness.fake;

import dev.hodos.harness.seam.EndGate;

public final class FakeEndGate implements EndGate {

  private int runs;

  public int runs() {
    return runs;
  }

  @Override
  public int run() {
    runs++;
    return 0;
  }
}
