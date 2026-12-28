package dev.hodos.core.nav;

import java.util.Locale;

public enum Arm {
  RAW,
  OWN,
  FLAT,
  SEARCH,
  HYBRID,
  NEIGHBOURS,
  TOOLS,
  MIXED,
  ORACLE,
  ONE_INDEX,
  TWO_LAYERS,
  PER_CONTEXT;

  public String label() {
    return name().toLowerCase(Locale.ROOT).replace('_', '-');
  }
}
