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
  ORACLE;

  public String label() {
    return name().toLowerCase(Locale.ROOT);
  }
}
