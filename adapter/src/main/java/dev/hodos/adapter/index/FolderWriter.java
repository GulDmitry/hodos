package dev.hodos.adapter.index;

import static dev.hodos.adapter.index.FolderTables.BUILDING;
import static dev.hodos.adapter.index.FolderTables.META;
import static dev.hodos.adapter.index.FolderTables.POSTINGS;
import static dev.hodos.adapter.index.FolderTables.RAW_POSTINGS;
import static dev.hodos.adapter.index.FolderTables.ROUTES;
import static dev.hodos.adapter.index.FolderTables.STATS;

import dev.hodos.core.index.IndexMeta;
import dev.hodos.core.index.IndexStats;
import dev.hodos.core.index.Route;
import dev.hodos.core.index.Segment;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/** Writes the tables of an index folder from segments by a streamed merge. */
final class FolderWriter {

  private static final String LAST_NONE = "\0";

  private final Path folder;
  private final Optional<Path> legacy;

  FolderWriter(Path folder, Optional<Path> legacy) {
    this.folder = folder;
    this.legacy = legacy;
  }

  /**
   * Replaces the folder with the tables; it reads as none until the last table is down, because the
   * marker file stays until then.
   */
  void write(Iterator<Segment> segments, Iterator<Route> routes, IndexMeta meta) {
    try {
      Trees.delete(folder);
      Files.createDirectories(folder);
      Files.createFile(folder.resolve(BUILDING));
      for (Path old : legacy.stream().toList()) {
        Files.deleteIfExists(old);
      }
      tables(segments, routes, meta);
      Files.delete(folder.resolve(BUILDING));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + folder, e);
    }
  }

  private void tables(Iterator<Segment> segments, Iterator<Route> routes, IndexMeta meta)
      throws IOException {
    List<String> names =
        Stream.concat(FolderTables.names().stream(), Stream.of(RAW_POSTINGS)).toList();
    try (RunSorters sorters = new RunSorters(folder, names)) {
      IndexStats stats = new SegmentFeed(sorters).feed(segments, routes, meta);
      for (String name : FolderTables.names()) {
        Iterator<TableLines.Row> rows =
            POSTINGS.equals(name)
                ? PostingBlocks.rows(sorters.merged(RAW_POSTINGS))
                : sorters.merged(name);
        SortedTableWriter.write(folder, name, ROUTES.equals(name) ? new Distinct(rows) : rows);
      }
      Files.writeString(folder.resolve(META), IndexJson.mapper().writeValueAsString(meta) + "\n");
      Files.writeString(folder.resolve(STATS), IndexJson.mapper().writeValueAsString(stats) + "\n");
    }
  }

  private static final class Distinct extends RowIterator {

    private final Iterator<TableLines.Row> rows;
    private final List<TableLines.Row> kept = new ArrayList<>();
    private TableLines.Row last = new TableLines.Row("", LAST_NONE);

    Distinct(Iterator<TableLines.Row> rows) {
      super();
      this.rows = rows;
    }

    @Override
    public boolean hasNext() {
      while (kept.isEmpty() && rows.hasNext()) {
        TableLines.Row row = rows.next();
        if (!row.equals(last)) {
          kept.add(row);
        }
      }
      return !kept.isEmpty();
    }

    @Override
    TableLines.Row pop() {
      last = kept.removeFirst();
      return last;
    }
  }
}
