package dev.hodos.core.layer;

import java.util.Locale;

public enum TypeFamily {
  TEXT,
  INTEGER,
  DECIMAL,
  BOOLEAN,
  TEMPORAL,
  BINARY,
  UUID;

  public String label() {
    return name().toLowerCase(Locale.ROOT);
  }
}
