package dev.hodos.core.graph;

import java.util.Arrays;
import java.util.Locale;

public enum EdgeKind {
  LINKS,
  MENTIONS,
  DEFINES,
  GOVERNS,
  TESTS,
  SUPERSEDES,
  SPECIFIES,
  REALIZES,
  PERSISTS,
  EXPOSES,
  EMITS,
  CONSUMES,
  RENDERS,
  DEPENDS_ON;

  public static EdgeKind named(String name, String source) {
    return Arrays.stream(values())
        .filter(kind -> kind.specName().equals(name))
        .findFirst()
        .orElseThrow(() -> new UnknownKindException(name, source));
  }

  private String specName() {
    return name().toLowerCase(Locale.ROOT).replace('_', '-');
  }
}
