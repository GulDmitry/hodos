package dev.hodos.core.index;

import java.util.Collections;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * Everything one page adds to an index: its nodes, the edges leaving it, its postings (word, then
 * node, then weight), the length of each node and the terms it declares.
 */
public record Segment(
    String page,
    List<IndexNode> nodes,
    List<IndexEdge> edges,
    SortedMap<String, SortedMap<String, Integer>> postings,
    SortedMap<String, Integer> lengths,
    List<IndexTerm> declarations) {

  public Segment {
    nodes = List.copyOf(nodes);
    edges = List.copyOf(edges);
    SortedMap<String, SortedMap<String, Integer>> copied = new TreeMap<>();
    postings.forEach(
        (word, held) -> copied.put(word, Collections.unmodifiableSortedMap(new TreeMap<>(held))));
    postings = Collections.unmodifiableSortedMap(copied);
    lengths = Collections.unmodifiableSortedMap(new TreeMap<>(lengths));
    declarations = List.copyOf(declarations);
  }
}
