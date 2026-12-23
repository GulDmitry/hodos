package dev.hodos.buildtools;

import java.util.Locale;

enum UncaughtLayer {
  NO_SCENARIO,
  SCENARIO_UNPINNED,
  TEST_FAKED_SEAM,
  RULE_BLIND,
  GATE_BLIND,
  REVIEW_MISSED;

  @Override
  public String toString() {
    return name().toLowerCase(Locale.ROOT).replace('_', '-');
  }
}
