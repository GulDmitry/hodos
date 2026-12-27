package dev.hodos.core.index;

import dev.hodos.core.graph.NodeKind;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.stream.Collectors;

public final class Shortlist {

  private final Index index;
  private final FlatIndex flat;

  public Shortlist(Index index, FlatIndex flat) {
    this.index = index;
    this.flat = flat;
  }

  public String top(String task, int k) {
    List<IndexNode> kept = ranked(task).stream().limit(k).toList();
    return kept.stream().map(this::lineOf).collect(Collectors.joining());
  }

  public List<String> rankedIds(String task) {
    return ranked(task).stream().map(node -> node.id()).toList();
  }

  private List<IndexNode> ranked(String task) {
    SortedMap<String, Double> scores = Bm25.scores(index.postings(), Words.of(task));
    return scores.entrySet().stream()
        .sorted(
            Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder())
                .thenComparing(Map.Entry.comparingByKey()))
        .map(Map.Entry::getKey)
        .flatMap(id -> index.nodes().stream().filter(node -> node.id().equals(id)))
        .filter(node -> node.kind() == NodeKind.REQUIREMENT)
        .toList();
  }

  private String lineOf(IndexNode node) {
    return flat.render(index.where(node::equals));
  }
}
