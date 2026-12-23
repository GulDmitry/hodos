package dev.hodos.core.profile;

import java.io.Serial;

public final class ProfileException extends IllegalArgumentException {

  @Serial private static final long serialVersionUID = 1L;

  public ProfileException(String message) {
    super(message);
  }

  public ProfileException(String message, Throwable cause) {
    super(message, cause);
  }
}
