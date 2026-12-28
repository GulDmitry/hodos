package dev.hodos.check;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.layer.FieldFact;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Predicate;

/**
 * The realisations of one concept in several mounts: a field {@code table.column} is one concept
 * whatever layer or mount reads it, one realisation a mount.
 */
final class Realisations {

  private static final int MIN_MOUNTS = 2;

  private Realisations() {}

  static Map<String, List<Realisation>> of(Graph graph, Predicate<Node> wanted) {
    List<String> mounts =
        graph.nodes().stream()
            .filter(node -> node.kind() == NodeKind.REPOSITORY)
            .map(Realisations::name)
            .toList();
    Map<String, Map<String, Realisation>> concepts = new TreeMap<>();
    graph.nodes().stream()
        .filter(node -> node.kind() == NodeKind.FIELD)
        .filter(wanted)
        .sorted(Comparator.comparing(Node::span).thenComparing(Node::id))
        .forEach(node ->
            mountOf(node, mounts)
                .ifPresent(mount ->
                    concepts
                        .computeIfAbsent(concept(node), _ -> new TreeMap<>())
                        .putIfAbsent(mount, new Realisation(mount, node))));
    Map<String, List<Realisation>> shared = new TreeMap<>();
    concepts.forEach((concept, byMount) -> {
      if (byMount.size() >= MIN_MOUNTS) {
        shared.put(concept, List.copyOf(byMount.values()));
      }
    });
    return shared;
  }

  private static Optional<String> mountOf(Node node, List<String> mounts) {
    return mounts.stream()
        .filter(mount -> node.span().file().startsWith(mount + "/"))
        .max(Comparator.comparingInt(String::length));
  }

  private static String concept(Node node) {
    String local = node.id().local().orElse("");
    String layer = FieldFact.layer(node.id()).orElse("");
    return local.substring(local.indexOf(layer + ":") + layer.length() + 1);
  }

  private static String name(Node repository) {
    String local = repository.id().local().orElse(repository.id().value());
    return local.substring(local.indexOf(':') + 1);
  }

  record Realisation(String mount, Node node) {}
}
