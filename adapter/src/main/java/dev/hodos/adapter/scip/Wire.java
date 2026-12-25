package dev.hodos.adapter.scip;

import com.google.protobuf.CodedInputStream;
import com.google.protobuf.WireFormat;
import dev.hodos.core.graph.Span;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** The two messages of {@code scip.proto} this layer reads, by field number, the rest skipped. */
final class Wire {

  private static final int DOCUMENTS = 2;
  private static final int PATH = 1;
  private static final int OCCURRENCES = 2;
  private static final int RANGE = 1;
  private static final int SYMBOL = 2;
  private static final int ROLES = 3;

  private Wire() {}

  static List<ScipIndex.Occurrence> occurrences(ScipIndex.Input input) throws IOException {
    List<ScipIndex.Occurrence> found = new ArrayList<>();
    CodedInputStream index = input.index().newCodedInput();
    for (int tag = index.readTag(); tag != 0; tag = index.readTag()) {
      if (WireFormat.getTagFieldNumber(tag) == DOCUMENTS) {
        document(input, CodedInputStream.newInstance(index.readByteBuffer()), found);
      } else {
        index.skipField(tag);
      }
    }
    return found;
  }

  private static void document(
      ScipIndex.Input input, CodedInputStream document, List<ScipIndex.Occurrence> found)
      throws IOException {
    String path = "";
    List<byte[]> occurrences = new ArrayList<>();
    for (int tag = document.readTag(); tag != 0; tag = document.readTag()) {
      switch (WireFormat.getTagFieldNumber(tag)) {
        case PATH -> path = document.readString();
        case OCCURRENCES -> occurrences.add(document.readByteArray());
        default -> document.skipField(tag);
      }
    }
    for (byte[] occurrence : occurrences) {
      found.add(occurrence(input, path, CodedInputStream.newInstance(occurrence)));
    }
  }

  private static ScipIndex.Occurrence occurrence(
      ScipIndex.Input input, String path, CodedInputStream message) throws IOException {
    int line = 0;
    boolean ranged = false;
    String symbol = "";
    int roles = 0;
    for (int tag = message.readTag(); tag != 0; tag = message.readTag()) {
      switch (WireFormat.getTagFieldNumber(tag)) {
        case RANGE -> {
          int value = first(message, tag);
          line = ranged ? line : value;
          ranged = true;
        }
        case SYMBOL -> symbol = message.readString();
        case ROLES -> roles = message.readInt32();
        default -> message.skipField(tag);
      }
    }
    String file = input.root().isEmpty() ? path : input.root() + "/" + path;
    return new ScipIndex.Occurrence(symbol, roles, new Span(file, line + 1, line + 1));
  }

  private static int first(CodedInputStream message, int tag) throws IOException {
    if (WireFormat.getTagWireType(tag) != WireFormat.WIRETYPE_LENGTH_DELIMITED) {
      return message.readInt32();
    }
    CodedInputStream packed = CodedInputStream.newInstance(message.readByteArray());
    return packed.isAtEnd() ? 0 : packed.readInt32();
  }
}
