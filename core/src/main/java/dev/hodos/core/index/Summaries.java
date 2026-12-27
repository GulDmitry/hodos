package dev.hodos.core.index;

import dev.hodos.core.port.SpecTree;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class Summaries {

  private final Map<String, GeneratedSummary> generated;

  public Summaries(List<GeneratedSummary> generated) {
    this.generated =
        generated.stream().collect(Collectors.toMap(GeneratedSummary::id, Function.identity()));
  }

  public List<GeneratedSummary> kept() {
    return generated.values().stream().sorted(Comparator.comparing(GeneratedSummary::id)).toList();
  }

  public Index served(Index index, SpecTree tree) {
    Open open = new Open(tree);
    return new Index(
        index.nodes().stream().map(node -> served(node, open)).toList(),
        index.edges(),
        index.terms(),
        index.postings(),
        index.routes(),
        index.meta());
  }

  private IndexNode served(IndexNode node, Open open) {
    return Optional.ofNullable(generated.get(node.id()))
        .filter(summary -> summary.freshFor(open.answer(node)))
        .map(summary ->
            new IndexNode(
                node.id(),
                node.kind(),
                node.span(),
                node.anchor(),
                node.tokens(),
                summary.text(),
                node.fields()))
        .orElse(node);
  }

  public Index expanded(Index index, SpecTree tree) {
    Open open = new Open(tree);
    Map<String, String> fresh = new TreeMap<>();
    index
        .nodes()
        .forEach(node ->
            Optional.ofNullable(generated.get(node.id()))
                .filter(summary -> summary.freshFor(open.answer(node)))
                .ifPresent(summary -> fresh.put(node.id(), summary.searched())));
    return new Index(
        index.nodes(),
        index.edges(),
        index.terms(),
        index.postings().plus(fresh),
        index.routes(),
        index.meta());
  }
}
