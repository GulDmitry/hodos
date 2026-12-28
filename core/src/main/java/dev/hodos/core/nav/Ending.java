package dev.hodos.core.nav;

import java.util.Locale;

public enum Ending {
  ANSWERED,
  HOP_LIMIT,
  TOKEN_LIMIT,
  MODEL_FAILURE,
  STALLED;

  public String label() {
    return name().toLowerCase(Locale.ROOT).replace('_', ' ');
  }
}
