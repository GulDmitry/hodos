package dev.hodos.core.nav;

import java.util.EnumSet;
import java.util.Locale;
import java.util.OptionalInt;

public enum Variant {
  PREFIXED,
  DESCRIBED_TODAY,
  DESCRIBED_EXAMPLE,
  CAP_1000,
  CAP_4000,
  TREE_ARGUMENT,
  PLAIN,
  ROUTE_IDS,
  OPEN_MANY,
  WITH_INDEX,
  INSTRUCTED,
  ENTRY_LINE,
  IDS,
  GROUPED,
  TERMS,
  INDEX_4000,
  CAPABILITY_PREFIX,
  SHORTLIST,
  TWO_LEVEL,
  GENERATED,
  SHORTLIST_EXPANDED,
  CONCERN,
  CONCERN_RULE;

  public String label() {
    return name().toLowerCase(Locale.ROOT).replace('_', '-');
  }

  // `plain` serves no hop saver; `route-ids`, `open-many` and `with-index` each serve one alone.
  public boolean routeIds() {
    return !EnumSet.of(PLAIN, OPEN_MANY, WITH_INDEX).contains(this);
  }

  public boolean manyIds() {
    return !EnumSet.of(PLAIN, ROUTE_IDS, WITH_INDEX).contains(this);
  }

  public boolean index() {
    return !EnumSet.of(PLAIN, ROUTE_IDS, OPEN_MANY).contains(this);
  }

  // These shape the `flat` arm's index and no other arm's.
  public boolean shapesIndex() {
    return EnumSet.of(
            IDS,
            GROUPED,
            TERMS,
            INDEX_4000,
            CAPABILITY_PREFIX,
            SHORTLIST,
            TWO_LEVEL,
            GENERATED,
            SHORTLIST_EXPANDED,
            CONCERN,
            CONCERN_RULE)
        .contains(this);
  }

  public OptionalInt cap() {
    return switch (this) {
      case CAP_1000 -> OptionalInt.of(1000);
      case CAP_4000 -> OptionalInt.of(4000);
      default -> OptionalInt.empty();
    };
  }
}
