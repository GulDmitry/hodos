package dev.hodos.cli.compose;

import dev.hodos.core.config.Reach;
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

  public String summaries(String configured) {
    return state
        .filter(_ -> Reach.SUMMARIES.equals(configured))
        .map(folder -> folder.resolve("summaries.json").toAbsolutePath().toString())
        .orElse(configured);
  }

  public boolean keepsState() {
    return state.isPresent();
  }
}
