package dev.hodos.core.port;

import java.io.Serial;

public class ModelException extends RuntimeException {

  @Serial private static final long serialVersionUID = 1L;

  public ModelException(String message) {
    super(message);
  }

  public ModelException(String message, Throwable cause) {
    super(message, cause);
  }
}
