package dev.hodos.core.model;

public record Finding(String gate, String path, int line, String message, boolean advisory) {

  public Finding(String gate, String path, int line, String message) {
    this(gate, path, line, message, false);
  }

  public Finding asAdvisory() {
    return new Finding(gate, path, line, message, true);
  }

  public FrozenFinding frozen() {
    return new FrozenFinding(gate, path, message);
  }
}
