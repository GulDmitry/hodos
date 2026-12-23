package dev.hodos.core.config;

import java.io.Serial;

public final class ConfigurationException extends IllegalArgumentException {

  @Serial private static final long serialVersionUID = 1L;

  public ConfigurationException(String message) {
    super(message);
  }

  public ConfigurationException(String message, Throwable cause) {
    super(message, cause);
  }
}
