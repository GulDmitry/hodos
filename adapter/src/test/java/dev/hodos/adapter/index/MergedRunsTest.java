package dev.hodos.adapter.index;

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

class MergedRunsTest {

  @Property(seed = "11")
  boolean whenSegmentsArriveInAnyOrderThenTheTablesAreEqualByteForByte(
      @ForAll long seed, @ForAll @IntRange(min = 1, max = 40) int runEntries) throws IOException {
    List<TableLines.Row> rows = new ArrayList<>();
    IntStream.range(0, 150)
        .forEach(i -> rows.add(new TableLines.Row("k" + new Random(i).nextInt(60), "v" + i)));
    List<TableLines.Row> shuffled = new ArrayList<>(rows);
    Collections.shuffle(shuffled, new Random(seed));
    try (TestFuzzFolderBuilder one = new TestFuzzFolderBuilder();
        TestFuzzFolderBuilder two = new TestFuzzFolderBuilder()) {
      SortedTableWriter.write(one.root(), "t", merged(one, rows, runEntries).iterator());
      SortedTableWriter.write(two.root(), "t", merged(two, shuffled, runEntries).iterator());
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
    IntStream.range(0, 150)
        .forEach(
            i -> rows.add(new TableLines.Row("k" + new Random(seed + i).nextInt(30), "v" + i)));
    try (TestFuzzFolderBuilder small = new TestFuzzFolderBuilder();
        TestFuzzFolderBuilder whole = new TestFuzzFolderBuilder()) {
      List<TableLines.Row> inTwos = merged(small, rows, 2);
      List<TableLines.Row> inOne = merged(whole, rows, 1_000_000);
      try (var left = Files.list(small.root())) {
        return inTwos.equals(inOne) && left.findAny().isEmpty();
      }
    }
  }

  private static List<TableLines.Row> merged(
      TestFuzzFolderBuilder folder, List<TableLines.Row> rows, int runEntries) {
    List<TableLines.Row> all = new ArrayList<>();
    try (MergedRuns runs = new MergedRuns(folder.root(), runEntries)) {
      rows.forEach(row -> runs.add(row.key(), row.value()));
      runs.merged().forEachRemaining(all::add);
    }
    return all;
  }
}
