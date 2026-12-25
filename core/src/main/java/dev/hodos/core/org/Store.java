package dev.hodos.core.org;

import java.util.Locale;

public enum Store {
  BUSINESS,
  INFRASTRUCTURE;

  public String label() {
    return name().toLowerCase(Locale.ROOT);
  }
}
