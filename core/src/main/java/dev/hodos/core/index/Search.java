package dev.hodos.core.index;

import dev.hodos.core.graph.NodeKind;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class Search {

  private final Index index;
  private final Synonyms synonyms;

  public Search(Index index) {
    this.index = index;
    synonyms = new Synonyms(index.terms());
  }

  public String answer(String query, Optional<NodeKind> kind) {
    Map<String, IndexNode> nodes =
        index.nodes().stream().collect(Collectors.toMap(IndexNode::id, Function.identity()));
    SortedMap<String, Double> scores =
        Bm25.scores(index.postings(), synonyms.expanded(Words.of(query)));
    return scores.entrySet().stream()
        .sorted(
            Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder())
                .thenComparing(Map.Entry.comparingByKey()))
        .map(scored -> nodes.get(scored.getKey()))
        .filter(node -> node != null && kind.map(node.kind()::equals).orElse(true))
        .map(Search::line)
        .collect(Collectors.joining());
  }

  private static String line(IndexNode node) {
    return node.id()
        + " "
        + node.kind().label()
        + " "
        + (node.summary().isEmpty() ? node.title() : node.summary())
        + "\n";
  }
}
