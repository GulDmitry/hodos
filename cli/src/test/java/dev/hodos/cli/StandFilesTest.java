package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StandFilesTest {

  @TempDir private Path folder;

  @Test
  void deletedFolderIsGoneWithEveryFileInIt() throws IOException {
    Path doomed = Files.createDirectories(folder.resolve("a/b"));
    Files.writeString(doomed.resolve("x.md"), "x");

    StandFiles.delete(folder.resolve("a"));

    assertThat(folder.resolve("a")).doesNotExist();
  }

  @Test
  void copiedTreeHoldsEveryFileButTheExpectedList() throws IOException {
    Path from = Files.createDirectories(folder.resolve("from/sub"));
    Files.writeString(from.resolve("x.md"), "x");
    Files.writeString(folder.resolve("from/expected.txt"), "e");

    StandFiles.copy(folder.resolve("from"), folder.resolve("to"));

    assertThat(folder.resolve("to/sub/x.md")).exists();
    assertThat(folder.resolve("to/expected.txt")).doesNotExist();
  }
}
