package dev.hodos.harness.port;

import java.util.Optional;

@FunctionalInterface
public interface Usage {
  Optional<String> report();
}
