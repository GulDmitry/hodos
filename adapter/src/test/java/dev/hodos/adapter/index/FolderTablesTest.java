package dev.hodos.adapter.index;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FolderTablesTest {

  @TempDir private Path root;

  @Test
  void whenTheFolderHoldsEveryTableAndBothStampsThenItIsComplete() {
    new IndexFolder(root.resolve(".hodos")).write(new TestIndexBuilder(3, 5).index());

    assertThat(new FolderTables(root.resolve(".hodos/index")).complete()).isTrue();
  }

  @Test
  void whenTheMetaStampIsNoJsonThenTheFolderIsNotComplete() throws IOException {
    new IndexFolder(root.resolve(".hodos")).write(new TestIndexBuilder(3, 5).index());
    Files.writeString(root.resolve(".hodos/index/meta.json"), "{");

    assertThat(new FolderTables(root.resolve(".hodos/index")).complete()).isFalse();
  }
}
