package dev.hodos.core.nav;

import java.io.Serial;

public final class ModelException extends RuntimeException {

  @Serial private static final long serialVersionUID = 1L;

  public ModelException(String message) {
    super(message);
  }
}
