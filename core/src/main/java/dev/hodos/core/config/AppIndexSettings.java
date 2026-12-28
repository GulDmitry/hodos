package dev.hodos.core.config;

import java.util.List;

public record AppIndexSettings(String path, List<String> outward, List<String> irreversible) {

  public AppIndexSettings {
    outward = List.copyOf(outward);
    irreversible = List.copyOf(irreversible);
  }

  public static AppIndexSettings defaults() {
    return new AppIndexSettings("app-index", List.of(), List.of());
  }
}
