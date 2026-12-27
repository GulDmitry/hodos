package dev.hodos.adapter.index;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SortedTableWriterTest {

  @TempDir private Path one;
  @TempDir private Path two;

  @Test
  void whenOneTableIsWrittenTwiceThenBothFilesAreEqualByteForByte() throws IOException {
    List<TableLines.Row> rows =
        List.of(
            new TableLines.Row("a", "1"),
            new TableLines.Row("b\tc", "two\nlines"),
            new TableLines.Row("d", ""));

    SortedTableWriter.write(one, "t", rows.iterator());
    SortedTableWriter.write(two, "t", rows.iterator());

    assertThat(Files.readAllBytes(one.resolve("t.tbl")))
        .isEqualTo(Files.readAllBytes(two.resolve("t.tbl")));
    assertThat(Files.readAllBytes(one.resolve("t.idx")))
        .isEqualTo(Files.readAllBytes(two.resolve("t.idx")));
  }
}
