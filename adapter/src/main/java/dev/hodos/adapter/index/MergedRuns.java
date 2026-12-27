package dev.hodos.adapter.index;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.PriorityQueue;
import java.util.Queue;

/**
 * Sorts rows that do not fit in memory: a bounded number are held, each full set is spilled as a
 * sorted run, and the runs are merged {@link #FAN_IN} at a time. Rows sort by key, then value, so
 * the merged order never depends on the order the rows arrived in.
 */
final class MergedRuns implements AutoCloseable {

  static final int FAN_IN = 64;

  private final Path folder;
  private final int runEntries;
  private final List<TableLines.Row> held = new ArrayList<>();
  private final List<Path> runs = new ArrayList<>();

  MergedRuns(Path folder, int runEntries) {
    this.folder = folder;
    this.runEntries = runEntries;
  }

  void add(String key, String value) {
    held.add(new TableLines.Row(key, value));
    if (held.size() >= runEntries) {
      spill();
    }
  }

  /** The rows in order; call once, after the last {@link #add}. */
  Iterator<TableLines.Row> merged() {
    if (runs.isEmpty()) {
      held.sort(TableLines.ORDER);
      return held.iterator();
    }
    spill();
    while (runs.size() > FAN_IN) {
      List<Path> group = new ArrayList<>(runs.subList(0, FAN_IN));
      runs.subList(0, FAN_IN).clear();
      Path joined = next();
      try (BufferedWriter out = Files.newBufferedWriter(joined, StandardCharsets.UTF_8)) {
        Iterator<TableLines.Row> rows = new RunsMerge(group);
        while (rows.hasNext()) {
          out.write(TableLines.line(rows.next()));
          out.write('\n');
        }
      } catch (IOException e) {
        throw new UncheckedIOException("Cannot merge runs in " + folder, e);
      }
      deleteAll(group);
      runs.add(joined);
    }
    return new RunsMerge(runs);
  }

  @Override
  public void close() {
    deleteAll(runs);
    runs.clear();
    held.clear();
  }

  private void spill() {
    held.sort(TableLines.ORDER);
    Path run = next();
    try (BufferedWriter out = Files.newBufferedWriter(run, StandardCharsets.UTF_8)) {
      for (TableLines.Row row : held) {
        out.write(TableLines.line(row));
        out.write('\n');
      }
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot spill a run to " + run, e);
    }
    held.clear();
    runs.add(run);
  }

  private Path next() {
    try {
      return Files.createTempFile(folder, "run-", ".run");
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot make a run in " + folder, e);
    }
  }

  private static void deleteAll(List<Path> files) {
    for (Path file : files) {
      try {
        Files.deleteIfExists(file);
      } catch (IOException e) {
        throw new UncheckedIOException("Cannot delete " + file, e);
      }
    }
  }

  private static final class RunsMerge implements Iterator<TableLines.Row> {

    private final Queue<Head> heads =
        new PriorityQueue<>((a, b) -> TableLines.ORDER.compare(a.row(), b.row()));

    RunsMerge(List<Path> files) {
      try {
        for (Path file : files) {
          push(open(file));
        }
      } catch (IOException e) {
        throw new UncheckedIOException("Cannot open " + files, e);
      }
    }

    @Override
    public boolean hasNext() {
      return !heads.isEmpty();
    }

    @Override
    public TableLines.Row next() {
      Head head = heads.poll();
      if (head == null) {
        throw new NoSuchElementException("No row is left");
      }
      try {
        push(head.reader());
      } catch (IOException e) {
        throw new UncheckedIOException("Cannot read a run after " + head.row().key(), e);
      }
      return head.row();
    }

    private static BufferedReader open(Path file) throws IOException {
      return Files.newBufferedReader(file, StandardCharsets.UTF_8);
    }

    private void push(BufferedReader reader) throws IOException {
      String line = reader.readLine();
      if (line == null) {
        reader.close();
      } else {
        heads.add(new Head(TableLines.row(line), reader));
      }
    }

    private record Head(TableLines.Row row, BufferedReader reader) {}
  }
}
