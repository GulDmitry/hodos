package dev.hodos.cli;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

final class TestIndexFolderBuilder {

  private TestIndexFolderBuilder() {}

  /** Every file of the tree's index folder with its name, in name order; empty with no folder. */
  static String bytes(Path tree) {
    Path folder = tree.resolve(".hodos/index");
    if (!Files.isDirectory(folder)) {
      return "";
    }
    try (Stream<Path> walk = Files.walk(folder)) {
      List<Path> files = walk.filter(Files::isRegularFile).sorted().toList();
      StringBuilder all = new StringBuilder();
      for (Path file : files) {
        all.append(folder.relativize(file))
            .append('\n')
            .append(new String(Files.readAllBytes(file), StandardCharsets.ISO_8859_1))
            .append('\n');
      }
      return all.toString();
    } catch (IOException e) {
      throw new UncheckedIOException("cannot read the folder " + folder, e);
    }
  }
}
