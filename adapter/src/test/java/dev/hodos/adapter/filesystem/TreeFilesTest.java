package dev.hodos.adapter.filesystem;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TreeFilesTest {

  @TempDir private Path root;

  @Test
  void governsGlobResolvesToTheSortedFilesItMatchesLeavingHiddenOnesOut() throws IOException {
    Files.createDirectories(root.resolve("tools/.cache"));
    Files.writeString(root.resolve("tools/b.sh"), "b\n");
    Files.writeString(root.resolve("tools/a.sh"), "a\n");
    Files.writeString(root.resolve("tools/.cache/c.sh"), "c\n");

    assertThat(new TreeFiles(root).governed(List.of("tools/**", "nav/**")))
        .isEqualTo(Map.of("glob:nav/**", "", "glob:tools/**", "tools/a.sh\ntools/b.sh"));
  }

  @Test
  void textsOfTheGlobsAreTheMatchedFilesByTheirPath() throws IOException {
    Files.createDirectories(root.resolve("api"));
    Files.writeString(root.resolve("api/orders.yaml"), "openapi: 3.1.0\n");
    Files.writeString(root.resolve("api/notes.md"), "notes\n");

    assertThat(new TreeFiles(root).texts(List.of("api/*.yaml")))
        .isEqualTo(Map.of("api/orders.yaml", "openapi: 3.1.0\n"));
  }

  @Test
  void bytesOfTheGlobsAreTheMatchedFilesByTheirPathLeavingTheOthersOut() throws IOException {
    Files.createDirectories(root.resolve("data"));
    Files.write(root.resolve("data/a.bin"), new byte[] {1, 0, 2});
    Files.write(root.resolve("data/b.bin"), new byte[] {3});
    Files.writeString(root.resolve("data/c.txt"), "c\n");

    assertThat(new TreeFiles(root).bytes(List.of("data/*.bin", "data/none")))
        .containsOnlyKeys("data/a.bin", "data/b.bin")
        .containsEntry("data/a.bin", new byte[] {1, 0, 2});
  }
}
