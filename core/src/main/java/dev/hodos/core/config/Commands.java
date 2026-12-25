package dev.hodos.core.config;

import java.util.List;

public record Commands(List<KnownTarget> known) {

  public Commands {
    known = List.copyOf(known);
  }

  public static Commands none() {
    return new Commands(List.of());
  }

  public record KnownTarget(String runner, String target, String reason) {}
}
