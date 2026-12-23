package dev.hodos.core.model;

public record Finding(String gate, String path, int line, String message) {

  public FrozenFinding frozen() {
    return new FrozenFinding(gate, path, message);
  }
}
