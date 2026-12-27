package dev.hodos.core.org.render;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.Stream;

/**
 * Finds the contexts a fact belongs to: the container its file lives in, through the repository
 * that owns it, and the contexts that container is part of. The first context is the home, the
 * others only name the fact.
 */
final class Homes {

  static final String CONTAINER = "container";

  private final Map<String, Node> containers = new HashMap<>();
  private final Map<String, Node> repositories = new HashMap<>();
  private final Map<String, List<String>> owned = new HashMap<>();
  private final Map<String, SortedSet<String>> contexts = new HashMap<>();

  Homes(Graph graph) {
    graph.nodes().stream()
        .filter(node -> node.kind() == NodeKind.CONTAINER)
        .forEach(node -> containers.put(node.id().value(), node));
    graph.nodes().stream()
        .filter(node -> node.kind() == NodeKind.REPOSITORY)
        .forEach(node -> repositories.put(name(node.id()), node));
    Map<String, NodeKind> kinds = new HashMap<>();
    graph.nodes().forEach(node -> kinds.put(node.id().value(), node.kind()));
    graph.edges().forEach(edge -> read(edge, kinds));
  }

  private void read(Edge edge, Map<String, NodeKind> kinds) {
    if (edge.kind() == EdgeKind.OWNS && kinds.get(edge.to().value()) == NodeKind.CONTAINER) {
      owned.computeIfAbsent(name(edge.from()), _ -> new ArrayList<>()).add(edge.to().value());
    }
    if (edge.kind() == EdgeKind.PART_OF && kinds.get(edge.to().value()) == NodeKind.CONTEXT) {
      contexts.computeIfAbsent(edge.from().value(), _ -> new TreeSet<>()).add(name(edge.to()));
    }
  }

  List<String> contextsOf(Node fact) {
    return container(fact)
        .map(id -> List.copyOf(contexts.getOrDefault(id, new TreeSet<>())))
        .orElse(List.of());
  }

  Optional<String> container(Node fact) {
    String named = fact.fields().get(CONTAINER);
    if (named != null && containers.containsKey("#container:" + named)) {
      return Optional.of("#container:" + named);
    }
    String file = fact.span().file();
    List<String> held =
        repositoryOf(file).map(owned::get).orElse(List.of()).stream().sorted().toList();
    return held.stream()
        .filter(id -> file.contains("/" + last(id) + "/"))
        .findFirst()
        .or(() -> held.stream().findFirst());
  }

  Optional<String> repositoryOf(String file) {
    return repositories.entrySet().stream()
        .flatMap(entry -> prefixes(entry.getKey(), entry.getValue()))
        .filter(prefix -> file.startsWith(prefix.folder() + "/"))
        .max(Comparator.comparingInt(prefix -> prefix.folder().length()))
        .map(Prefix::repository);
  }

  private static Stream<Prefix> prefixes(String repository, Node node) {
    return Stream.of(repository, node.span().file()).map(folder -> new Prefix(repository, folder));
  }

  private static String last(String id) {
    return id.substring(id.lastIndexOf('/') + 1);
  }

  static String name(CanonicalId id) {
    String local = id.local().orElse(id.value());
    return local.substring(local.indexOf(':') + 1);
  }

  private record Prefix(String repository, String folder) {}
}
