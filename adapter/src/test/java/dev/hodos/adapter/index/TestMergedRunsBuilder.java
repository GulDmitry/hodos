package dev.hodos.adapter.index;

import dev.hodos.adapter.fuzz.TestFuzzFolderBuilder;
import java.util.ArrayList;
import java.util.List;

/** Rows pushed through a {@code MergedRuns} cut into runs of a given size, read back in order. */
final class TestMergedRunsBuilder {

  private TestMergedRunsBuilder() {}

  static List<TableLines.Row> merged(
      TestFuzzFolderBuilder folder, List<TableLines.Row> rows, int runEntries) {
    List<TableLines.Row> all = new ArrayList<>();
    try (MergedRuns runs = new MergedRuns(folder.root(), runEntries)) {
      rows.forEach(row -> runs.add(row.key(), row.value()));
      runs.merged().forEachRemaining(all::add);
    }
    return all;
  }
}
