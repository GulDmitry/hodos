package dev.hodos.core.config;

import java.util.List;

public record Wording(List<String> markers) {

  public Wording {
    markers = List.copyOf(markers);
  }

  public static Wording none() {
    return new Wording(List.of());
  }
}
