package dev.hodos.check;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.Glob;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class Depths {

  private final SiteRoutes routes;
  private final PathMentions mentions = new PathMentions();

  Depths(SiteRoutes routes) {
    this.routes = routes;
  }

  static Set<String> documents(Graph graph) {
    return graph.nodes().stream()
        .filter(node -> node.kind() == NodeKind.DOCUMENT)
        .map(node -> node.span().file())
        .collect(Collectors.toCollection(TreeSet::new));
  }

  static List<String> matching(List<String> globs, Set<String> documents) {
    return globs.stream()
        .map(Glob::new)
        .flatMap(glob -> documents.stream().filter(glob::matches))
        .distinct()
        .toList();
  }

  SortedMap<String, Set<String>> next(SpecTree tree, Set<String> documents) {
    Graph graph = tree.graph();
    Map<CanonicalId, Node> nodes =
        graph.nodes().stream().collect(Collectors.toMap(Node::id, Function.identity()));
    SortedMap<String, Set<String>> next = new TreeMap<>();
    for (Edge edge : graph.edges()) {
      Optional<CanonicalId> to =
          switch (edge.kind()) {
            case LINKS -> routes.reached(edge, documents);
            case MENTIONS -> Optional.of(edge.to()).filter(_ -> edge.resolved());
            case null, default -> Optional.empty();
          };
      to.ifPresent(each ->
          next.merge(
              owner(edge.from(), nodes), targets(owner(each, nodes), documents), Depths::union));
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
            .ifPresent(named -> next.merge(document, named, Depths::union)));
    return next;
  }

  static SortedMap<String, Integer> walk(Map<String, Set<String>> next, Collection<String> starts) {
    SortedMap<String, Integer> depths = new TreeMap<>();
    Collection<String> level = starts;
    for (int depth = 0; !level.isEmpty(); depth++) {
      int at = depth;
      level =
          level.stream()
              .filter(document -> depths.putIfAbsent(document, at) == null)
              .flatMap(document -> next.getOrDefault(document, Set.of()).stream())
              .collect(Collectors.toCollection(TreeSet::new));
    }
    return depths;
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
