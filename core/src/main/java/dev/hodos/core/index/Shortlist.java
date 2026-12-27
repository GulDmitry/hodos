package dev.hodos.core.index;

import dev.hodos.core.graph.NodeKind;
import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class Shortlist {

  private final IndexReads reads;
  private final FlatIndex flat;

  public Shortlist(IndexReads reads, FlatIndex flat) {
    this.reads = reads;
    this.flat = flat;
  }

  public String top(String task, int k) {
    return String.join("", lines(task, 0, k));
  }

  /** Lines {@code from} to {@code from + most - 1} of the whole answer. */
  public List<String> lines(String task, int from, int most) {
    return ranked(task, (long) from + most).stream()
        .skip(from)
        .limit(most)
        .map(this::lineOf)
        .toList();
  }

  public List<String> rankedIds(String task) {
    return ranked(task, Integer.MAX_VALUE).stream().map(IndexNode::id).collect(Collectors.toList());
  }

  private List<IndexNode> ranked(String task, long needed) {
    return Bm25.best(reads, Words.of(task), node -> node.kind() == NodeKind.REQUIREMENT, needed);
  }

  private String lineOf(IndexNode node) {
    return flat.render(
        new Index(
            List.of(node),
            List.of(),
            List.of(),
            new Postings(new TreeMap<>(), new TreeMap<>()),
            List.of(),
            IndexMeta.of("", "", "", new TreeMap<>())));
  }
}
