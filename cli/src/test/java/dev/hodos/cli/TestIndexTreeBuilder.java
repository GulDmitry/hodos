package dev.hodos.cli;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

final class TestIndexTreeBuilder {

  static final String REQUIREMENT = "### Requirement: Gates\nA gate SHALL read.\n";

  private final Path root;

  TestIndexTreeBuilder(Path root) {
    this.root = root;
  }

  void write() throws IOException {
    Files.createDirectories(root.resolve("openspec/specs/check"));
    Files.writeString(
        root.resolve("openspec/specs/check/spec.md"),
        "# check Specification\n\n## Requirements\n\n" + REQUIREMENT);
  }
}
