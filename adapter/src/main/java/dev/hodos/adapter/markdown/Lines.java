package dev.hodos.adapter.markdown;

import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import org.commonmark.node.Node;
import org.commonmark.node.SourceSpan;

final class Lines {

  private final String file;

  Lines(String file) {
    this.file = file;
  }

  Span of(Node node, Span parent) {
    List<SourceSpan> spans = node.getSourceSpans();
    if (spans.isEmpty()) {
      return parent;
    }
    return new Span(file, spans.getFirst().getLineIndex() + 1, spans.getLast().getLineIndex() + 1);
  }

  static Stream<Node> children(Node parent) {
    return Stream.iterate(parent.getFirstChild(), Objects::nonNull, Node::getNext);
  }
}
