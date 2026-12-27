package dev.hodos.nav;

import dev.hodos.core.port.ModelException;
import java.io.Serial;

public final class SpendException extends ModelException {

  @Serial private static final long serialVersionUID = 1L;

  public SpendException(String message) {
    super(message);
  }
}
