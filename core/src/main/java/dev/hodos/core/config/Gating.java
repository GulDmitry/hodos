package dev.hodos.core.config;

import java.util.List;

/** The advisory gates the configuration sets gating: their findings stay as they are. */
public record Gating(List<String> gates) {

  public Gating {
    gates = List.copyOf(gates);
  }

  public static List<String> advisory() {
    return List.of(
        "hidden", "drift", "navigability", "meaning", "architecture", "layers", "patterns");
  }

  public static Gating none() {
    return new Gating(List.of());
  }

  public static Gating of(String... gates) {
    return new Gating(List.of(gates));
  }

  public boolean sets(String gate) {
    return gates.contains(gate);
  }
}
