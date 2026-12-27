package dev.hodos.advise;

import dev.hodos.core.advise.Evidence;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.advise.Recommender;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.Table;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class OneSourceRecommender implements Recommender {

  static final String KIND = "one-source";
  static final Evidence EVIDENCE =
      new Evidence(
          false,
          "the one-source ablation of `hodos nav`; docs/research/consistency.md, Consequences,"
              + " gives the direction");

  @Override
  public List<Recommendation> recommend(SpecTree tree, List<Finding> findings) {
    Graph graph = tree.graph();
    List<PlacedTable> tables =
        graph.nodes().stream()
            .filter(node -> node.kind() == NodeKind.DOCUMENT)
            .map(node -> node.span().file())
            .distinct()
            .sorted()
            .flatMap(file ->
                tree.document(file).stream()
                    .flatMap(document -> document.blocks().stream())
                    .flatMap(
                        block -> block instanceof Table table ? Stream.of(table) : Stream.empty())
                    .map(table -> new PlacedTable(file, table)))
            .toList();
    return Stream.of(
            CopiedTables.of(graph, tables),
            tables.stream().flatMap(table -> CountColumns.of(graph, table)),
            terms(graph))
        .flatMap(each -> each)
        .toList();
  }

  private static Stream<Recommendation> terms(Graph graph) {
    List<Node> terms =
        graph.nodes().stream()
            .filter(node -> node.kind() == NodeKind.TERM)
            .sorted(Comparator.comparing(Node::id))
            .toList();
    Map<String, Long> glossaries =
        terms.stream()
            .collect(Collectors.groupingBy(node -> node.span().file(), Collectors.counting()));
    Map<String, SortedSet<String>> defined = new TreeMap<>();
    terms.forEach(node -> {
      String local = node.id().local().orElse("");
      defined
          .computeIfAbsent(
              local.substring(local.lastIndexOf(':') + 1).toLowerCase(Locale.ROOT),
              _ -> new TreeSet<>())
          .add(node.span().file());
    });
    return defined.entrySet().stream()
        .filter(term -> term.getValue().size() > 1)
        .map(term -> once(term.getKey(), term.getValue(), glossaries));
  }

  private static Recommendation once(
      String term, SortedSet<String> defining, Map<String, Long> glossaries) {
    List<String> files =
        defining.stream()
            .sorted(
                Comparator.comparingLong((String file) -> -glossaries.getOrDefault(file, 0L))
                    .thenComparing(Comparator.naturalOrder()))
            .toList();
    return new Recommendation(
        KIND,
        files,
        "define `"
            + term
            + "` once, in `"
            + files.getFirst()
            + "`, and link it from "
            + files.stream()
                .skip(1)
                .map(file -> "`" + file + "`")
                .collect(Collectors.joining(", ")),
        List.of(),
        EVIDENCE);
  }
}
