package dev.hodos.adapter.http;

import java.io.Serial;

public final class HttpFailure extends RuntimeException {

  @Serial private static final long serialVersionUID = 1L;

  public HttpFailure(String message, Throwable cause) {
    super(message, cause);
  }
}
