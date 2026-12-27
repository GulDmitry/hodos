package dev.hodos.buildtools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

final class TestSourceFilesBuilder {

  private final Path directory;

  TestSourceFilesBuilder(Path directory) {
    this.directory = directory;
  }

  void file(String file, String text) throws IOException {
    Files.createDirectories(directory.resolve(file).getParent());
    Files.writeString(directory.resolve(file), text);
  }
}
