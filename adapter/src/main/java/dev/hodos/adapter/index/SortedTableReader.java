package dev.hodos.adapter.index;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import org.jspecify.annotations.Nullable;

/**
 * Reads one table by binary search over its fixed-width records, one positional read a probe; no
 * channel and no record is held between two calls.
 */
final class SortedTableReader {

  private static final int CHUNK = 16 * 1024;

  private final Path data;
  private final Path index;

  SortedTableReader(Path folder, String name) {
    data = folder.resolve(name + SortedTableWriter.DATA);
    index = folder.resolve(name + SortedTableWriter.INDEX);
  }

  boolean complete() {
    try {
      if (!Files.isRegularFile(data) || !Files.isRegularFile(index)) {
        return false;
      }
      long size = Files.size(index);
      if (size < SortedTableWriter.HEADER) {
        return false;
      }
      try (FileChannel in = FileChannel.open(index, StandardOpenOption.READ)) {
        ByteBuffer header = read(in, 0, SortedTableWriter.HEADER);
        int width = header.getInt();
        long count = header.getLong();
        long recordSize = recordSize(width);
        if (size != SortedTableWriter.HEADER + count * recordSize) {
          return false;
        }
        if (count == 0) {
          return Files.size(data) == 0;
        }
        Entry last = record(in, width, count - 1);
        return last.offset() + last.length() == Files.size(data);
      }
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + index, e);
    }
  }

  Optional<String> get(String key) {
    List<TableLines.Row> found = scan(key, other -> other.equals(key), 1);
    return found.isEmpty() ? Optional.empty() : Optional.of(found.getFirst().value());
  }

  /**
   * The rows from the first key not below {@code from}, while {@code whileKey} holds, at most
   * {@code most}.
   */
  List<TableLines.Row> scan(String from, Predicate<String> whileKey, int most) {
    try (FileChannel in = FileChannel.open(index, StandardOpenOption.READ)) {
      ByteBuffer header = read(in, 0, SortedTableWriter.HEADER);
      int width = header.getInt();
      long count = header.getLong();
      Entry first = lowerBound(in, width, count, from);
      List<TableLines.Row> rows = new ArrayList<>();
      if (first == null || most <= 0) {
        return rows;
      }
      try (FileChannel lines = FileChannel.open(data, StandardOpenOption.READ)) {
        collect(lines, first.offset(), whileKey, most, rows);
      }
      return rows;
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + index, e);
    }
  }

  private @Nullable Entry lowerBound(FileChannel in, int width, long count, String key)
      throws IOException {
    long low = 0;
    long high = count;
    @Nullable Entry found = null;
    while (low < high) {
      long middle = (low + high) >>> 1;
      Entry probe = record(in, width, middle);
      if (probe.key().compareTo(key) < 0) {
        low = middle + 1;
      } else {
        high = middle;
        found = probe;
      }
    }
    return found;
  }

  private static long recordSize(int width) {
    return (long) width + Long.BYTES + Integer.BYTES;
  }

  private static Entry record(FileChannel in, int width, long at) throws IOException {
    ByteBuffer bytes =
        read(in, SortedTableWriter.HEADER + at * recordSize(width), (int) recordSize(width));
    byte[] key = new byte[width];
    bytes.get(key);
    int end = width;
    while (end > 0 && key[end - 1] == 0) {
      end--;
    }
    return new Entry(
        new String(key, 0, end, StandardCharsets.UTF_8), bytes.getLong(), bytes.getInt());
  }

  private static ByteBuffer read(FileChannel in, long position, int size) throws IOException {
    ByteBuffer buffer = ByteBuffer.allocate(size);
    long at = position;
    while (buffer.hasRemaining()) {
      int got = in.read(buffer, at);
      if (got < 0) {
        throw new IOException("Table cut short");
      }
      at += got;
    }
    return buffer.flip();
  }

  private static void collect(
      FileChannel lines,
      long start,
      Predicate<String> whileKey,
      int most,
      List<TableLines.Row> rows)
      throws IOException {
    ByteArrayOutputStream pending = new ByteArrayOutputStream();
    long at = start;
    boolean going = true;
    while (going && rows.size() < most) {
      ByteBuffer chunk = ByteBuffer.allocate(CHUNK);
      int got = lines.read(chunk, at);
      if (got < 0) {
        going = false;
      } else {
        at += got;
        byte[] bytes = chunk.array();
        for (int i = 0; i < got && going; i++) {
          if (bytes[i] == '\n') {
            TableLines.Row row =
                TableLines.row(new String(pending.toByteArray(), StandardCharsets.UTF_8));
            pending.reset();
            if (whileKey.test(row.key())) {
              rows.add(row);
              going = rows.size() < most;
            } else {
              going = false;
            }
          } else {
            pending.write(bytes[i]);
          }
        }
      }
    }
  }

  private record Entry(String key, long offset, int length) {}
}
