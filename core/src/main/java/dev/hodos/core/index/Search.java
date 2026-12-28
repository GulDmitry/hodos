package dev.hodos.core.index;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.page.Lines;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public final class Search {

  private final IndexReads reads;
  private final Synonyms synonyms;
  private final Dense dense;

  public Search(IndexReads reads, Dense dense) {
    this.reads = reads;
    synonyms = new Synonyms(reads);
    this.dense = dense;
  }

  public String answer(String query, Optional<NodeKind> kind) {
    return String.join("", lines(query, kind, 0, Integer.MAX_VALUE));
  }

  /**
   * Lines {@code from} to {@code from + most - 1} of the whole answer, each ending in a newline.
   */
  public List<String> lines(String query, Optional<NodeKind> kind, int from, int most) {
    long needed = (long) from + most;
    return ranked(query, kind, needed).stream().skip(from).limit(most).map(Search::line).toList();
  }

  /** The lines of the answer, ranked only as far as a reader goes: a page is never the whole. */
  public Lines streamed(String query, Optional<NodeKind> kind) {
    return new RankedLines(this, query, kind);
  }

  public List<String> ranked(String query, Optional<NodeKind> kind) {
    return ranked(query, kind, Integer.MAX_VALUE).stream().map(IndexNode::id).toList();
  }

  List<IndexNode> ranked(String query, Optional<NodeKind> kind, long needed) {
    List<String> words = synonyms.expanded(Words.of(query));
    Predicate<IndexNode> keep = node -> kind.map(node.kind()::equals).orElse(true);
    List<String> nearest = dense.ranked(query);
    if (nearest.isEmpty()) {
      return Bm25.best(reads, words, keep, needed);
    }
    SortedMap<String, Double> scores = Bm25.scores(reads, words);
    List<String> lexical =
        scores.entrySet().stream()
            .sorted(
                Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder())
                    .thenComparing(Map.Entry.comparingByKey()))
            .map(Map.Entry::getKey)
            .toList();
    return Hybrid.fused(lexical, nearest).stream()
        .map(reads::node)
        .flatMap(Optional::stream)
        .filter(keep)
        .collect(Collectors.toList());
  }

  static String line(IndexNode node) {
    return node.id()
        + " "
        + node.kind().label()
        + " "
        + (node.summary().isEmpty() ? node.title() : node.summary())
        + "\n";
  }
}
