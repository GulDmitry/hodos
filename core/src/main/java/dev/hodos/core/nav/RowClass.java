package dev.hodos.core.nav;

import java.util.Locale;

public enum RowClass {
  AS_IS,
  TO_BE,
  INTENT;

  public String label() {
    return name().toLowerCase(Locale.ROOT).replace('_', '-');
  }
}
