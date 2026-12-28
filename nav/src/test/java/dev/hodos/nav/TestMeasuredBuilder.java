package dev.hodos.nav;

import dev.hodos.core.nav.Accuracy;
import dev.hodos.core.nav.Arm;
import dev.hodos.nav.Comparison.Measured;

final class TestMeasuredBuilder {

  private TestMeasuredBuilder() {}

  static Measured run(Arm arm, String id, double f1, double precision, double billed) {
    return new Measured(
        arm.label(),
        new TestRanBuilder()
            .arm(arm)
            .gold(id, new Accuracy(f1, precision, f1, false))
            .tokensRead(100)
            .build()
            .score(),
        billed);
  }
}
