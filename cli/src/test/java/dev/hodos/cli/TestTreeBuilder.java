package dev.hodos.cli;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

final class TestTreeBuilder {

  private final Path root;

  TestTreeBuilder(Path root) {
    this.root = root;
  }

  Path stand(String fixture) throws IOException, URISyntaxException {
    Path source =
        Path.of(Objects.requireNonNull(getClass().getResource("/.stand/" + fixture)).toURI());
    copy(source, root);
    Files.createDirectories(root.resolve(".git"));
    Files.writeString(root.resolve(".gitignore"), "*.local.txt\n");
    return root;
  }

  Path own(String folder) throws IOException {
    copy(Path.of(System.getProperty("hodos.root")).resolve(folder), root.resolve(folder));
    return root;
  }

  private static void copy(Path source, Path target) throws IOException {
    List<Path> files;
    try (Stream<Path> walk = Files.walk(source)) {
      files = walk.filter(Files::isRegularFile).toList();
    }
    files.forEach(file -> copy(source, file, target));
  }

  private static void copy(Path source, Path file, Path into) {
    Path target = into.resolve(source.relativize(file).toString());
    try {
      Files.createDirectories(Objects.requireNonNull(target.getParent()));
      Files.copy(file, target);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot copy " + file, e);
    }
  }
}
