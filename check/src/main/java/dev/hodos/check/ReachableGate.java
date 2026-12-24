package dev.hodos.check;

import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.model.Finding;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.Glob;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class ReachableGate implements Gate {

  private static final String ID = "reachable";

  private final List<String> roots;
  private final SiteRoutes routes;
  private final PathMentions mentions = new PathMentions();

  public ReachableGate(List<String> roots, SiteRoutes routes) {
    this.roots = List.copyOf(roots);
    this.routes = routes;
  }

  @Override
  public String id() {
    return ID;
  }

  @Override
  public GateResult run(SpecTree tree) {
    Graph graph = tree.graph();
    Map<CanonicalId, Node> nodes =
        graph.nodes().stream().collect(Collectors.toMap(Node::id, Function.identity()));
    Set<String> documents =
        graph.nodes().stream()
            .filter(node -> node.kind() == NodeKind.DOCUMENT)
            .map(node -> node.span().file())
            .collect(Collectors.toCollection(TreeSet::new));
    Set<String> reached = reached(tree, graph, nodes, documents);
    List<String> notices = new ArrayList<>();
    roots.stream()
        .filter(root -> documents.stream().noneMatch(new Glob(root)::matches))
        .forEach(root -> notices.add("root `" + root + "` matches no document of the tree"));
    if (!tree.kinds().contains(NodeKind.REQUIREMENT)) {
      notices.add("the profile gives no requirements, so only documents were checked for reach");
    }
    Stream<Finding> pages =
        documents.stream()
            .filter(document -> !reached.contains(document))
            .map(document ->
                new Finding(
                    ID,
                    document,
                    1,
                    "document `" + document + "` is linked from no document a root reaches"));
    Stream<Finding> requirements =
        graph.nodes().stream()
            .filter(node -> node.kind() == NodeKind.REQUIREMENT)
            .filter(node -> !reached.contains(node.span().file()))
            .map(node ->
                new Finding(
                    ID,
                    node.span().file(),
                    node.span().firstLine(),
                    "requirement `"
                        + node.id().value()
                        + "` is linked or mentioned from no document a root reaches"));
    return new GateResult(
        Stream.concat(pages, requirements)
            .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line))
            .toList(),
        notices);
  }

  private Set<String> reached(
      SpecTree tree, Graph graph, Map<CanonicalId, Node> nodes, Set<String> documents) {
    Map<String, Set<String>> next = new TreeMap<>();
    for (Edge edge : graph.edges()) {
      Optional<CanonicalId> to =
          switch (edge.kind()) {
            case LINKS -> routes.reached(edge, documents);
            case MENTIONS -> Optional.of(edge.to()).filter(_ -> edge.resolved());
            case null, default -> Optional.empty();
          };
      to.ifPresent(each ->
          next.merge(
              owner(edge.from(), nodes),
              targets(owner(each, nodes), documents),
              ReachableGate::union));
    }
    documents.forEach(document ->
        tree.document(document)
            .map(page ->
                union(
                    mentions.named(page, documents),
                    routes
                        .owned(page)
                        .flatMap(path -> targets(path, documents).stream())
                        .collect(Collectors.toSet())))
            .ifPresent(named -> next.merge(document, named, ReachableGate::union)));
    Set<String> reached = new HashSet<>();
    Deque<String> toWalk = new ArrayDeque<>();
    roots.stream()
        .map(Glob::new)
        .forEach(root -> documents.stream().filter(root::matches).forEach(toWalk::add));
    while (!toWalk.isEmpty()) {
      String document = toWalk.pop();
      if (reached.add(document)) {
        toWalk.addAll(next.getOrDefault(document, Set.of()));
      }
    }
    return reached;
  }

  private static String owner(CanonicalId id, Map<CanonicalId, Node> nodes) {
    Node node = nodes.get(id);
    return node == null ? id.scope() : node.span().file();
  }

  private static Set<String> targets(String path, Set<String> documents) {
    String index = path.replaceFirst("/?$", "/README.md").replaceFirst("^/", "");
    if (documents.contains(path)) {
      return Set.of(path);
    }
    if (documents.contains(index)) {
      return Set.of(index);
    }
    String folder = path.replaceFirst("/+$", "") + "/";
    return documents.stream()
        .filter(document -> document.startsWith(folder))
        .collect(Collectors.toSet());
  }

  private static Set<String> union(Set<String> one, Set<String> other) {
    return Stream.concat(one.stream(), other.stream()).collect(Collectors.toSet());
  }
}
