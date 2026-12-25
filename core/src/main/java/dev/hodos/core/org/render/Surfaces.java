package dev.hodos.core.org.render;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.org.Calls;
import dev.hodos.core.org.Ownership;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * What each mounted repository serves and calls, read from the facts in its folder: an operation is
 * served; a fact with a {@code request} or {@code publishes} field makes that call, one with a
 * {@code listens} field listens to that queue.
 */
final class Surfaces {

  static final String REQUEST = "request";
  static final String PUBLISHES = "publishes";
  static final String LISTENS = "listens";

  private Surfaces() {}

  static List<Calls.Surface> of(Graph graph, Homes homes) {
    Map<String, Set<String>> serves = new TreeMap<>();
    Map<String, List<Calls.Call>> requests = new TreeMap<>();
    Map<String, List<Calls.Call>> publishes = new TreeMap<>();
    Map<String, Set<String>> listens = new TreeMap<>();
    for (Node node : graph.nodes()) {
      homes
          .repositoryOf(node.span().file())
          .ifPresent(repository -> {
            if (node.kind() == NodeKind.OPERATION) {
              served(node)
                  .ifPresent(
                      name -> serves.computeIfAbsent(repository, _ -> new TreeSet<>()).add(name));
            }
            call(node, REQUEST, requests, repository);
            call(node, PUBLISHES, publishes, repository);
            queue(node, LISTENS, listens, repository);
          });
    }
    Set<String> repositories = new TreeSet<>(serves.keySet());
    repositories.addAll(requests.keySet());
    repositories.addAll(publishes.keySet());
    repositories.addAll(listens.keySet());
    return repositories.stream()
        .map(repository ->
            new Calls.Surface(
                Ownership.repositoryId(repository),
                serves.getOrDefault(repository, Set.of()),
                requests.getOrDefault(repository, List.of()),
                publishes.getOrDefault(repository, List.of()),
                listens.getOrDefault(repository, Set.of())))
        .toList();
  }

  private static Optional<String> served(Node node) {
    String verb = node.fields().get("verb");
    String path = node.fields().get("path");
    if (node.fields().containsKey("unresolved")) {
      return Optional.empty();
    }
    return Optional.of(verb != null && path != null ? verb + " " + path : Homes.name(node.id()));
  }

  private static void call(
      Node node, String field, Map<String, List<Calls.Call>> into, String repository) {
    String text = node.fields().get(field);
    if (text != null && !text.isBlank()) {
      into.computeIfAbsent(repository, _ -> new ArrayList<>())
          .add(new Calls.Call(text, node.span()));
    }
  }

  private static void queue(
      Node node, String field, Map<String, Set<String>> into, String repository) {
    String text = node.fields().get(field);
    if (text != null && !text.isBlank()) {
      into.computeIfAbsent(repository, _ -> new TreeSet<>()).add(text);
    }
  }
}
