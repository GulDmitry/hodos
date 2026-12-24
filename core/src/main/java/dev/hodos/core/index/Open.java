package dev.hodos.core.index;

import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SpecTree;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class Open {

  private final SpecTree tree;

  public Open(SpecTree tree) {
    this.tree = tree;
  }

  public SortedMap<String, String> texts(Index index) {
    SortedMap<String, String> texts = new TreeMap<>();
    index.nodes().forEach(node -> texts.put(node.id(), answer(node)));
    return texts;
  }

  public String answer(IndexNode node) {
    Span span = node.span();
    return tree.text(span.file()).stream()
            .flatMap(String::lines)
            .skip(span.firstLine() - 1L)
            .limit(span.lastLine() - span.firstLine() + 1L)
            .collect(Collectors.joining("\n"))
            .stripTrailing()
        + "\n";
  }
}
