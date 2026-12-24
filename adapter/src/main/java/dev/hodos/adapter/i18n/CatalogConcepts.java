package dev.hodos.adapter.i18n;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.layer.FieldFact;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

final class CatalogConcepts {

  private final NavigableMap<String, String> prefixes = new TreeMap<>();
  private final String layer;

  CatalogConcepts(Map<String, String> prefixes, String layer) {
    prefixes.forEach(
        (concept, prefix) -> this.prefixes.put(concept.toLowerCase(Locale.ROOT), prefix));
    this.layer = layer;
  }

  boolean isEmpty() {
    return prefixes.isEmpty();
  }

  Optional<CanonicalId> named(String word) {
    return Optional.of(word.toLowerCase(Locale.ROOT))
        .filter(prefixes::containsKey)
        .flatMap(this::id);
  }

  List<Node> fields(List<Node> keys) {
    return prefixes.entrySet().stream()
        .flatMap(concept -> field(concept.getKey(), concept.getValue() + ".", keys).stream())
        .toList();
  }

  private Optional<Node> field(String concept, String opening, List<Node> keys) {
    List<Node> held =
        keys.stream()
            .filter(node -> node.fields().getOrDefault(Node.KEY, "").startsWith(opening))
            .toList();
    SortedSet<String> values =
        held.stream()
            .map(node -> node.fields().getOrDefault(Node.KEY, "").substring(opening.length()))
            .map(rest -> rest.contains(".") ? rest.substring(0, rest.indexOf('.')) : rest)
            .collect(Collectors.toCollection(TreeSet::new));
    return held.stream()
        .findFirst()
        .flatMap(first ->
            id(concept)
                .map(id ->
                    new Node(
                        id,
                        NodeKind.FIELD,
                        layer,
                        first.span(),
                        new TreeMap<>(Map.of(FieldFact.VALUES, String.join("\n", values))))));
  }

  private Optional<CanonicalId> id(String concept) {
    String table = concept.contains(".") ? concept.substring(0, concept.indexOf('.')) : concept;
    return FieldFact.named(layer, Set.of(table), concept);
  }
}
