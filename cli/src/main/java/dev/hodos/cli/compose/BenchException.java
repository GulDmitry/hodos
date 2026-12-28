package dev.hodos.cli.compose;

import java.io.Serial;

public final class BenchException extends IllegalStateException {

  @Serial private static final long serialVersionUID = 1L;

  public BenchException(String message, Throwable cause) {
    super(message, cause);
  }
}
