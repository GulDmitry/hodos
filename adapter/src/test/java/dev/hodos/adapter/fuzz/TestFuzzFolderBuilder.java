package dev.hodos.adapter.fuzz;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

public final class TestFuzzFolderBuilder implements AutoCloseable {

  private final Path root;

  public TestFuzzFolderBuilder() throws IOException {
    root =
        Files.createDirectories(
            Path.of(System.getProperty("java.io.tmpdir")).resolve("hodos-" + UUID.randomUUID()));
  }

  public Path root() {
    return root;
  }

  public Path file(String name, byte[] content) throws IOException {
    return Files.write(root.resolve(name), content);
  }

  @Override
  public void close() throws IOException {
    List<Path> files;
    try (Stream<Path> walk = Files.walk(root)) {
      files = walk.sorted(Comparator.reverseOrder()).toList();
    }
    for (Path file : files) {
      Files.delete(file);
    }
  }
}
