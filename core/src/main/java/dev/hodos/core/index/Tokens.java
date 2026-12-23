package dev.hodos.core.index;

final class Tokens {

  private static final int DIVISOR = 4;

  private Tokens() {}

  static int of(String text) {
    return Math.ceilDiv(text.length(), DIVISOR);
  }

  static int chars(int tokens) {
    return tokens * DIVISOR;
  }
}
