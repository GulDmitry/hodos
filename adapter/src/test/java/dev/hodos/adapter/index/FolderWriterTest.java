package dev.hodos.adapter.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.index.Index;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FolderWriterTest {

  @TempDir private Path root;

  @Test
  void whenTheFolderHoldsOneStaleFileThenWritingReplacesTheWholeFolder() throws IOException {
    Path folder = root.resolve("index");
    Files.createDirectories(folder);
    Path stale = Files.writeString(folder.resolve("stale.txt"), "old");
    TestIndexBuilder builder = new TestIndexBuilder(3, 5);
    Index index = builder.index();

    new FolderWriter(folder, Optional.empty())
        .write(builder.segments(index, 2).iterator(), index.routes().iterator(), index.meta());

    assertThat(stale).doesNotExist();
    assertThat(folder.resolve("nodes.tbl")).exists();
    assertThat(folder.resolve("building")).doesNotExist();
  }
}
