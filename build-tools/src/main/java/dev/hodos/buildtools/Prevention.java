package dev.hodos.buildtools;

import java.util.Locale;

enum Prevention {
  RULE_TEST,
  LINTER,
  TYPE,
  SCENARIO;

  @Override
  public String toString() {
    return name().toLowerCase(Locale.ROOT).replace('_', '-');
  }
}
