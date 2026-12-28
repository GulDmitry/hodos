package dev.hodos.core.appindex;

import java.io.Serial;

public final class UnreadableAppIndex extends RuntimeException {

  @Serial private static final long serialVersionUID = 1L;

  public UnreadableAppIndex(String message, Throwable cause) {
    super(message, cause);
  }
}
