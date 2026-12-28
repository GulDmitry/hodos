package dev.hodos.core.appindex;

import java.util.Locale;

public enum Effect {
  READ,
  WRITE,
  OUTWARD,
  IRREVERSIBLE;

  public boolean confirmed() {
    return this == OUTWARD || this == IRREVERSIBLE;
  }

  public String label() {
    return name().toLowerCase(Locale.ROOT);
  }
}
