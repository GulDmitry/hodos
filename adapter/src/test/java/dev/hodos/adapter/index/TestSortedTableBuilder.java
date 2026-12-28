package dev.hodos.adapter.index;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/** A table {@code t} of keys {@code k00000} on, each holding {@code v<number>}. */
final class TestSortedTableBuilder {

  private TestSortedTableBuilder() {}

  static void write(Path folder, int keys) throws IOException {
    List<TableLines.Row> rows = new ArrayList<>();
    IntStream.range(0, keys)
        .forEach(i -> rows.add(new TableLines.Row(String.format("k%05d", i), "v" + i)));
    SortedTableWriter.write(folder, "t", rows.iterator());
  }
}
