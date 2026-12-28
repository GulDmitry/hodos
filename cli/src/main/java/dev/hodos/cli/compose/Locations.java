package dev.hodos.cli.compose;

import java.nio.file.Path;
import java.util.Optional;

/** Where a run keeps its settings and its state when they do not lie in the tree it reads. */
public record Locations(Optional<Path> config, Optional<Path> state) {

  public static Locations none() {
    return new Locations(Optional.empty(), Optional.empty());
  }

  public Path configFile(Path root) {
    return config.orElseGet(() -> root.resolve("hodos.yml"));
  }

  public Path stateFolder(Path root) {
    return state.orElseGet(() -> root.resolve(".hodos"));
  }
}
