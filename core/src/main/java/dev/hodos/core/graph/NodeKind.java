package dev.hodos.core.graph;

import java.util.Arrays;
import java.util.Locale;

public enum NodeKind {
  DOCUMENT,
  SECTION,
  CAPABILITY,
  REQUIREMENT,
  SCENARIO,
  CHANGE,
  DECISION,
  RULE,
  TERM,
  CODE_SYMBOL,
  TEST,
  ENTITY,
  FIELD,
  STATE,
  TRANSITION,
  OPERATION,
  MESSAGE,
  SCREEN,
  UI_STATE,
  COPY_KEY,
  COMPONENT;

  public static NodeKind named(String name, String source) {
    return Arrays.stream(values())
        .filter(kind -> kind.specName().equals(name))
        .findFirst()
        .orElseThrow(() -> new UnknownKindException(name, source));
  }

  private String specName() {
    return name().toLowerCase(Locale.ROOT).replace('_', '-');
  }
}
