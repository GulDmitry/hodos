package dev.hodos.core.page;

public final class Tokens {

  private static final int DIVISOR = 4;

  private Tokens() {}

  public static int of(String text) {
    return Math.ceilDiv(text.length(), DIVISOR);
  }

  public static int chars(int tokens) {
    return tokens * DIVISOR;
  }
}
