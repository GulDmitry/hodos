package dev.hodos.advise;

import dev.hodos.core.advise.Evidence;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.advise.Recommender;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.model.Finding;
import dev.hodos.core.port.SpecTree;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class FlattenIndexRecommender implements Recommender {

  private static final Evidence EVIDENCE =
      new Evidence(
          false,
          "the flatten-index ablation of `hodos nav`; docs/research/retrieval.md gives the"
              + " direction");

  private final Optional<String> entry;
  private final Predicate<Finding> exempt;

  // Depth comes from the graph, not a finding, so `exempt` judges each requirement as a
  // `navigability` finding.
  public FlattenIndexRecommender(Optional<String> entry, Predicate<Finding> exempt) {
    this.entry = entry;
    this.exempt = exempt;
  }

  @Override
  public List<Recommendation> recommend(SpecTree tree, List<Finding> findings) {
    return entry.stream().flatMap(page -> flatten(tree, page, exempt)).toList();
  }

  private static Stream<Recommendation> flatten(
      SpecTree tree, String entry, Predicate<Finding> exempt) {
    Map<String, String> previous = walk(pages(tree), entry);
    List<Node> deep =
        tree.graph().nodes().stream()
            .filter(node -> node.kind() == NodeKind.REQUIREMENT)
            .filter(node -> chain(previous, node.span().file()).size() > 2)
            .filter(node ->
                !exempt.test(
                    new Finding(
                        "navigability", node.span().file(), node.span().firstLine(), "depth")))
            .sorted(Comparator.comparing(Node::id))
            .toList();
    if (deep.isEmpty()) {
      return Stream.empty();
    }
    List<String> targets = new ArrayList<>(List.of(entry));
    deep.forEach(node -> targets.add(node.id().value()));
    return Stream.of(
        new Recommendation(
            "flatten-index",
            targets,
            "link every page holding a requirement from `" + entry + "`: a one-level index",
            deep.stream().map(node -> depth(previous, node)).toList(),
            EVIDENCE));
  }

  private static String depth(Map<String, String> previous, Node node) {
    List<String> chain = chain(previous, node.span().file());
    return "depth "
        + (chain.size() - 1)
        + " of `"
        + node.id().value()
        + "`: "
        + chain.stream().map(page -> "`" + page + "`").collect(Collectors.joining(" → "));
  }

  private static SortedMap<String, SortedSet<String>> pages(SpecTree tree) {
    Map<CanonicalId, String> files = new TreeMap<>();
    tree.graph().nodes().forEach(node -> files.putIfAbsent(node.id(), node.span().file()));
    SortedMap<String, SortedSet<String>> links = new TreeMap<>();
    tree.graph().edges().stream()
        .filter(edge -> edge.kind() == EdgeKind.LINKS && edge.resolved())
        .filter(edge -> files.containsKey(edge.from()) && files.containsKey(edge.to()))
        .forEach((Edge edge) ->
            links
                .computeIfAbsent(files.get(edge.from()), _ -> new TreeSet<>())
                .add(files.get(edge.to())));
    return links;
  }

  // A breadth-first walk: each page reached maps to the page it was first reached from.
  private static Map<String, String> walk(
      SortedMap<String, SortedSet<String>> links, String entry) {
    Map<String, String> previous = new TreeMap<>(Map.of(entry, entry));
    Deque<String> queue = new ArrayDeque<>(List.of(entry));
    while (!queue.isEmpty()) {
      String page = queue.removeFirst();
      for (String next : links.getOrDefault(page, Collections.emptySortedSet())) {
        if (previous.putIfAbsent(next, page) == null) {
          queue.addLast(next);
        }
      }
    }
    return previous;
  }

  private static List<String> chain(Map<String, String> previous, String page) {
    List<String> chain = new ArrayList<>();
    String at = page;
    while (previous.containsKey(at) && !chain.contains(at)) {
      chain.addFirst(at);
      at = previous.getOrDefault(at, at);
    }
    return previous.containsKey(page) ? chain : List.of();
  }
}
