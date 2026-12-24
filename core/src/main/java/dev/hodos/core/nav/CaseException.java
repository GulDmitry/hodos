package dev.hodos.core.nav;

import java.io.Serial;

public final class CaseException extends IllegalArgumentException {

  @Serial private static final long serialVersionUID = 1L;

  public CaseException(String message) {
    super(message);
  }

  public CaseException(String message, Throwable cause) {
    super(message, cause);
  }
}
