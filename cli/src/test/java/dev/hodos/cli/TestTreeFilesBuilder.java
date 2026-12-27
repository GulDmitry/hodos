package dev.hodos.cli;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

final class TestTreeFilesBuilder {

  private TestTreeFilesBuilder() {}

  static Map<String, String> read(Path root) throws IOException {
    Map<String, String> files = new TreeMap<>();
    try (Stream<Path> walked = Files.walk(root)) {
      for (Path file : walked.filter(Files::isRegularFile).toList()) {
        files.put(root.relativize(file).toString(), Files.readString(file));
      }
    }
    return files;
  }

  static long requirements(Path root) throws IOException {
    return read(root).values().stream()
        .flatMap(String::lines)
        .filter(line -> line.startsWith("### Requirement: "))
        .count();
  }
}
