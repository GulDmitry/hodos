package dev.hodos.adapter.filesystem;

import dev.hodos.core.config.ConfigurationException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class LeakTerms {

  private final Path root;

  public LeakTerms(Path root) {
    this.root = root;
  }

  public List<String> read(String source) {
    Path file = root.resolve(source);
    if (!Files.isRegularFile(file)) {
      return List.of();
    }
    if (!new GitIgnore(root).ignores(file, false)) {
      throw new ConfigurationException(
          file + ": the leak terms file is not ignored by git, so its terms would be tracked");
    }
    try {
      return Files.readAllLines(file).stream()
          .map(String::strip)
          .filter(line -> !line.isEmpty() && !line.startsWith("#"))
          .toList();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }
}
