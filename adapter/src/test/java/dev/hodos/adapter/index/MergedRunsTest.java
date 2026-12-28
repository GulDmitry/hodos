package dev.hodos.adapter.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.fuzz.TestFuzzFolderBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;
import org.junit.jupiter.api.Test;

class MergedRunsTest {

  @Property(seed = "11")
  boolean whenSegmentsArriveInAnyOrderThenTheTablesAreEqualByteForByte(
      @ForAll long seed, @ForAll @IntRange(min = 1, max = 40) int runEntries) throws IOException {
    List<TableLines.Row> rows = new ArrayList<>();
    Random keys = new Random(7);
    IntStream.range(0, 150)
        .forEach(i -> rows.add(new TableLines.Row("k" + keys.nextInt(60), "v" + i)));
    List<TableLines.Row> shuffled = new ArrayList<>(rows);
    Collections.shuffle(shuffled, new Random(seed));
    try (TestFuzzFolderBuilder one = new TestFuzzFolderBuilder();
        TestFuzzFolderBuilder two = new TestFuzzFolderBuilder()) {
      SortedTableWriter.write(
          one.root(), "t", TestMergedRunsBuilder.merged(one, rows, runEntries).iterator());
      SortedTableWriter.write(
          two.root(), "t", TestMergedRunsBuilder.merged(two, shuffled, runEntries).iterator());
      return Arrays.equals(
              Files.readAllBytes(one.root().resolve("t.tbl")),
              Files.readAllBytes(two.root().resolve("t.tbl")))
          && Arrays.equals(
              Files.readAllBytes(one.root().resolve("t.idx")),
              Files.readAllBytes(two.root().resolve("t.idx")));
    }
  }

  @Property(seed = "12")
  boolean whenRunHoldsTwoEntriesAndHundredSegmentsArriveThenTheTablesEqualThoseOfOneRun(
      @ForAll long seed) throws IOException {
    List<TableLines.Row> rows = new ArrayList<>();
    Random keys = new Random(seed);
    IntStream.range(0, 150)
        .forEach(i -> rows.add(new TableLines.Row("k" + keys.nextInt(30), "v" + i)));
    try (TestFuzzFolderBuilder small = new TestFuzzFolderBuilder();
        TestFuzzFolderBuilder whole = new TestFuzzFolderBuilder()) {
      List<TableLines.Row> inTwos = TestMergedRunsBuilder.merged(small, rows, 2);
      List<TableLines.Row> inOne = TestMergedRunsBuilder.merged(whole, rows, 1_000_000);
      try (var left = Files.list(small.root())) {
        return inTwos.equals(inOne) && left.findAny().isEmpty();
      }
    }
  }

  @Test
  void whenMoreRunsThanTheFanInAreSpilledThenTheRowsComeOutByKeyThenValue() throws IOException {
    List<TableLines.Row> rows =
        IntStream.range(0, MergedRuns.FAN_IN * 2 + 1)
            .mapToObj(i -> new TableLines.Row("k" + i * 7 % 13, "v" + i))
            .toList();
    try (TestFuzzFolderBuilder folder = new TestFuzzFolderBuilder()) {
      assertThat(TestMergedRunsBuilder.merged(folder, rows, 1))
          .containsExactlyElementsOf(rows.stream().sorted(TableLines.ORDER).toList());
    }
  }
}
