package dev.hodos.core.index;

import dev.hodos.core.graph.NodeKind;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.stream.Collectors;

/** A tree that declares no capability: its documents rank in the capabilities' place. */
final class DocumentRoutes {

  private final IndexReads reads;
  private final Synonyms synonyms;
  private final int requirements;

  DocumentRoutes(IndexReads reads, Synonyms synonyms, int requirements) {
    this.reads = reads;
    this.synonyms = synonyms;
    this.requirements = requirements;
  }

  List<String> lines(String task, int from, int most) {
    SortedMap<String, Double> scores = Bm25.scores(reads, synonyms.expanded(Words.of(task)));
    Map<String, Double> best = new HashMap<>();
    scores.forEach((id, score) ->
        reads.node(id).ifPresent(node -> best.merge(node.span().file(), score, Math::max)));
    return best.entrySet().stream()
        .sorted(
            Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder())
                .thenComparing(Map.Entry::getKey))
        .flatMap(each -> line(each.getKey(), scores).stream())
        .skip(from)
        .limit(most)
        .toList();
  }

  private Optional<String> line(String file, Map<String, Double> scores) {
    List<IndexNode> nodes = reads.fileNodes(file);
    return nodes.stream()
        .filter(node -> node.kind() == NodeKind.DOCUMENT)
        .findFirst()
        .map(document -> document.id() + " search: " + bestOthers(nodes, document, scores) + "\n");
  }

  private String bestOthers(List<IndexNode> nodes, IndexNode document, Map<String, Double> scores) {
    return nodes.stream()
        .filter(node -> !node.equals(document) && scores.containsKey(node.id()))
        .sorted(
            Comparator.comparing(
                    (IndexNode node) -> scores.get(node.id()), Comparator.reverseOrder())
                .thenComparing(IndexNode::id))
        .limit(requirements)
        .map(IndexNode::id)
        .collect(Collectors.joining(" "));
  }
}
