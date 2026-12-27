package dev.hodos.adapter.treesitter;

import java.nio.file.Path;
import java.util.Optional;

final class SourceLanguage {

  private SourceLanguage() {}

  static boolean known(Path file) {
    return of(file.toString()).isPresent();
  }

  static Optional<String> of(String name) {
    if (name.endsWith(".php")) {
      return Optional.of("php");
    }
    return name.endsWith(".ts") && !name.endsWith(".d.ts")
        ? Optional.of("typescript")
        : Optional.empty();
  }
}
