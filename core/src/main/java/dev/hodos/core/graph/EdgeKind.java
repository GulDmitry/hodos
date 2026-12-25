package dev.hodos.core.graph;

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
  DEPENDS_ON,
  PART_OF,
  RUNS,
  OWNS;

  public String label() {
    return KindNames.label(this);
  }

  public static EdgeKind named(String name, String source) {
    return KindNames.named(values(), name, source);
  }
}
