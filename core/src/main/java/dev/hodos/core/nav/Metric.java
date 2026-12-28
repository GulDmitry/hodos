package dev.hodos.core.nav;

import java.util.Locale;

public enum Metric {
  RECALL(false),
  PRECISION(false),
  F1(false),
  MRR(true),
  RECALL_AT_10(true);

  private final boolean ranked;

  Metric(boolean ranked) {
    this.ranked = ranked;
  }

  /** True for a metric read from an arm's ranking, false for one read from a model's answer. */
  public boolean ranked() {
    return ranked;
  }

  public String key() {
    return name().toLowerCase(Locale.ROOT).replace('_', '-');
  }
}
