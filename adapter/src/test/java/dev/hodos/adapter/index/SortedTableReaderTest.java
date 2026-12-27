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

  @Test
  void whenMoreRowsFollowThanTheMostAskedForThenOnlyThatManyAreReadAcrossChunks()
      throws IOException {
    TestSortedTableBuilder.write(small, 5_000);

    assertThat(new SortedTableReader(small, "t").scan("k00100", _ -> true, 2))
        .extracting(TableLines.Row::key)
        .containsExactly("k00100", "k00101");
  }

  @Test
  void whenTheKeyLeavesThePrefixThenTheScanStopsThereAcrossChunks() throws IOException {
    TestSortedTableBuilder.write(small, 5_000);

    assertThat(new SortedTableReader(small, "t").scan("k0010", key -> key.startsWith("k0010"), 100))
        .extracting(TableLines.Row::key)
        .hasSize(10)
        .first()
        .isEqualTo("k00100");
  }

  @Test
  void whenTheWhileConditionFailsOnOneKeyThenTheScanEndsBeforeLaterKeysThatHoldIt()
      throws IOException {
    TestSortedTableBuilder.write(small, 10);

    assertThat(new SortedTableReader(small, "t").scan("", key -> !"k00003".equals(key), 100))
        .extracting(TableLines.Row::key)
        .containsExactly("k00000", "k00001", "k00002");
  }
}
