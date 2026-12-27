package dev.hodos.adapter.index;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;

/**
 * Writes one table: the lines sorted by key in {@code name.tbl}, and in {@code name.idx} one
 * fixed-width record a line (its key padded with zero bytes, its offset, its length) behind a
 * header of the key width and the line count. The same lines give the same bytes.
 */
final class SortedTableWriter {

  static final String DATA = ".tbl";
  static final String INDEX = ".idx";
  static final int HEADER = Integer.BYTES + Long.BYTES;

  private SortedTableWriter() {}

  static void write(Path folder, String name, Iterator<TableLines.Row> rows) throws IOException {
    Path data = folder.resolve(name + DATA);
    Path spool = folder.resolve(name + ".spool");
    int width = 0;
    long count = 0;
    long offset = 0;
    String last = null;
    try (OutputStream dataOut = new BufferedOutputStream(Files.newOutputStream(data));
        DataOutputStream spoolOut =
            new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(spool)))) {
      while (rows.hasNext()) {
        TableLines.Row row = rows.next();
        if (last != null && last.compareTo(row.key()) > 0) {
          throw new IllegalArgumentException("Rows of " + name + " are not in key order");
        }
        last = row.key();
        byte[] key = row.key().getBytes(StandardCharsets.UTF_8);
        byte[] line = (TableLines.line(row) + "\n").getBytes(StandardCharsets.UTF_8);
        dataOut.write(line);
        spoolOut.writeInt(key.length);
        spoolOut.write(key);
        spoolOut.writeLong(offset);
        spoolOut.writeInt(line.length);
        width = Math.max(width, key.length);
        offset += line.length;
        count++;
      }
    }
    try (DataInputStream in =
            new DataInputStream(new BufferedInputStream(Files.newInputStream(spool)));
        OutputStream out =
            new BufferedOutputStream(Files.newOutputStream(folder.resolve(name + INDEX)))) {
      out.write(ByteBuffer.allocate(HEADER).putInt(width).putLong(count).array());
      for (long i = 0; i < count; i++) {
        byte[] key = new byte[width];
        int length = in.readInt();
        in.readFully(key, 0, length);
        out.write(key);
        out.write(
            ByteBuffer.allocate(Long.BYTES + Integer.BYTES)
                .putLong(in.readLong())
                .putInt(in.readInt())
                .array());
      }
    } finally {
      Files.deleteIfExists(spool);
    }
  }
}
