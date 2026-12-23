package dev.hodos.core.graph;

import java.io.Serial;

public final class UnknownKindException extends IllegalArgumentException {

  @Serial private static final long serialVersionUID = 1L;

  private final String kind;
  private final String source;

  public UnknownKindException(String kind, String source) {
    super("kind `" + kind + "` is not one of the closed kinds, in `" + source + "`");
    this.kind = kind;
    this.source = source;
  }

  public String kind() {
    return kind;
  }

  public String source() {
    return source;
  }
}
