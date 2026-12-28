package dev.hodos.adapter.scip;

import com.google.protobuf.ByteString;
import com.google.protobuf.CodedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

final class TestScipBuilder {

  static final String ORDER = "scip-java maven acme orders 1.0 acme/Orders#place().";

  private static final int DEFINITION = 1;

  private final List<byte[]> documents = new ArrayList<>();

  TestScipBuilder document(String path, Occurrence... occurrences) {
    documents.add(
        write(out -> {
          out.writeString(1, path);
          for (Occurrence each : occurrences) {
            out.writeByteArray(2, each.bytes());
          }
        }));
    return this;
  }

  static Occurrence definition(String symbol, int line) {
    return new Occurrence(symbol, line, DEFINITION, true);
  }

  static Occurrence reference(String symbol, int line) {
    return new Occurrence(symbol, line, 0, true);
  }

  static Occurrence unpackedReference(String symbol, int line) {
    return new Occurrence(symbol, line, 0, false);
  }

  ScipIndex.Input input(String mount, String indexed, String checkedOut) {
    return new ScipIndex.Input(
        mount, "../" + mount, "../" + mount + "/index.scip", build(), indexed, checkedOut);
  }

  ByteString build() {
    return ByteString.copyFrom(
        write(out -> {
          out.writeByteArray(1, write(metadata -> metadata.writeString(3, "file:///work")));
          for (byte[] document : documents) {
            out.writeByteArray(2, document);
          }
        }));
  }

  private static byte[] write(Body body) {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    try {
      CodedOutputStream out = CodedOutputStream.newInstance(bytes);
      body.write(out);
      out.flush();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write after " + bytes.size() + " bytes", e);
    }
    return bytes.toByteArray();
  }

  record Occurrence(String symbol, int line, int roles, boolean packed) {

    byte[] bytes() {
      return write(this::fields);
    }

    private void fields(CodedOutputStream out) throws IOException {
      if (packed) {
        byte[] range =
            write(values -> {
              values.writeInt32NoTag(line);
              values.writeInt32NoTag(0);
              values.writeInt32NoTag(5);
            });
        out.writeByteArray(1, range);
      } else {
        out.writeInt32(1, line);
        out.writeInt32(1, 0);
        out.writeInt32(1, 5);
      }
      out.writeString(2, symbol);
      out.writeInt32(3, roles);
    }
  }

  @FunctionalInterface
  private interface Body {
    void write(CodedOutputStream out) throws IOException;
  }
}
