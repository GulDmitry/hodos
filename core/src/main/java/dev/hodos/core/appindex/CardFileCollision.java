package dev.hodos.core.appindex;

import java.io.Serial;

public final class CardFileCollision extends RuntimeException {

  @Serial private static final long serialVersionUID = 1L;

  public CardFileCollision(String message) {
    super(message);
  }
}
