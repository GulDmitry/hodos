package dev.hodos.harness.budget;

final class Unreadable extends RuntimeException {

  private static final long serialVersionUID = 1L;

  Unreadable(String line) {
    super(line);
  }
}
