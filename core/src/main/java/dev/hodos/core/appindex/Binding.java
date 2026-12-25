package dev.hodos.core.appindex;

import java.util.Locale;

public enum Binding {
  OPERATION,
  ROUTE;

  public String label() {
    return name().toLowerCase(Locale.ROOT);
  }
}
