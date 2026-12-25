package dev.hodos.core.graph;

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
  COMPONENT,
  SYSTEM,
  CONTAINER,
  INSTANCE,
  REPOSITORY,
  CONTEXT;

  public String label() {
    return KindNames.label(this);
  }

  public static NodeKind named(String name, String source) {
    return KindNames.named(values(), name, source);
  }
}
