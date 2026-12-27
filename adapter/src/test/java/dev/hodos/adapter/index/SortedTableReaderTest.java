package dev.hodos.adapter.index;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SortedTableReaderTest {

  @TempDir private Path small;

  @Test
  void whenKeyIsAbsentThenTheLookupIsEmpty() throws IOException {
    TestSortedTableBuilder.write(small, 10);

    assertThat(new SortedTableReader(small, "t").get("k00003x")).isEqualTo(Optional.empty());
  }

  @Test
  void whenTableIsCutShortThenItIsNotComplete() throws IOException {
    TestSortedTableBuilder.write(small, 10);
    Path data = small.resolve("t.tbl");
    Files.write(
        data, java.util.Arrays.copyOf(Files.readAllBytes(data), (int) Files.size(data) - 3));

    assertThat(new SortedTableReader(small, "t").complete()).isFalse();
  }
}
