package dev.hodos.adapter.filesystem;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

final class Repository {

  private Repository() {}

  static Optional<Path> around(Path start) {
    for (Path folder = start; folder != null; folder = folder.getParent()) {
      if (Files.exists(folder.resolve(".git"))) {
        return Optional.of(folder);
      }
    }
    return Optional.empty();
  }
}
