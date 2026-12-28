package dev.hodos.adapter.index;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** One {@link MergedRuns} a table, each spilling into its own folder, which closing removes. */
final class RunSorters implements AutoCloseable {

  private static final int RUN_ENTRIES = 50_000;

  private final Path folder;
  private final Map<String, MergedRuns> sorters = new LinkedHashMap<>();

  RunSorters(Path folder, List<String> names) throws IOException {
    this.folder = folder;
    for (String name : names) {
      sorters.put(name, new MergedRuns(Files.createDirectories(runs(name)), RUN_ENTRIES));
    }
  }

  void add(String table, String key, String value) {
    Objects.requireNonNull(sorters.get(table)).add(key, value);
  }

  Iterator<TableLines.Row> merged(String table) {
    return Objects.requireNonNull(sorters.get(table)).merged();
  }

  @Override
  public void close() throws IOException {
    for (String name : sorters.keySet()) {
      Trees.delete(runs(name));
    }
  }

  private Path runs(String name) {
    return folder.resolve("runs-" + name);
  }
}
