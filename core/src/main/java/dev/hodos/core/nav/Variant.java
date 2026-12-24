package dev.hodos.core.nav;

import java.util.Locale;
import java.util.OptionalInt;

public enum Variant {
  PREFIXED,
  DESCRIBED_TODAY,
  DESCRIBED_EXAMPLE,
  CAP_1000,
  CAP_4000,
  TREE_ARGUMENT;

  public String label() {
    return name().toLowerCase(Locale.ROOT).replace('_', '-');
  }

  public OptionalInt cap() {
    return switch (this) {
      case CAP_1000 -> OptionalInt.of(1000);
      case CAP_4000 -> OptionalInt.of(4000);
      default -> OptionalInt.empty();
    };
  }
}
