package dev.hodos.adapter.filesystem;

import java.io.Serial;

public final class RevisionException extends RuntimeException {

  @Serial private static final long serialVersionUID = 1L;

  public RevisionException(String message) {
    super(message);
  }
}
