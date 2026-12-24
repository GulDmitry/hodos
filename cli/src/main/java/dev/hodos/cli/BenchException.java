package dev.hodos.cli;

import java.io.Serial;

final class BenchException extends IllegalStateException {

  @Serial private static final long serialVersionUID = 1L;

  BenchException(String message, Throwable cause) {
    super(message, cause);
  }
}
