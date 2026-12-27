package dev.hodos.rules;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

final class TreeFiles {

  private final Path root = Path.of(System.getProperty("hodos.root"));

  List<String> underIfPresent(String folder) {
    return Files.isDirectory(root.resolve(folder)) ? under(folder) : List.of();
  }

  List<String> under(String folder) {
    try (Stream<Path> paths = Files.walk(root.resolve(folder))) {
      return paths
          .filter(Files::isRegularFile)
          .map(path -> root.relativize(path).toString().replace('\\', '/'))
          .sorted()
          .toList();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot list the files under " + folder, e);
    }
  }
}
