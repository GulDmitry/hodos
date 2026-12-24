package dev.hodos.advise;

import dev.hodos.core.advise.Evidence;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.advise.Recommender;
import dev.hodos.core.graph.Node;
import dev.hodos.core.model.Finding;
import dev.hodos.core.port.SpecTree;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class TypedFieldRecommender implements Recommender {

  private static final Evidence EVIDENCE =
      new Evidence(
          false,
          "the typed-field ablation of `hodos nav`, settling whether an id list"
              + " outnavigates prose");

  private final Set<String> joins = Set.of("", "and", "or");

  @Override
  public List<Recommendation> recommend(SpecTree tree, List<Finding> findings) {
    Set<String> ids =
        tree.graph().nodes().stream()
            .filter(node -> IdPrefix.of(node).isPresent())
            .map(node -> node.id().local().orElseThrow())
            .map(local -> local.substring(local.lastIndexOf(':') + 1))
            .collect(Collectors.toSet());
    return tree.graph().nodes().stream()
        .sorted(Comparator.comparing(Node::id))
        .flatMap(
            node -> node.fields().entrySet().stream().flatMap(field -> typed(node, field, ids)))
        .toList();
  }

  private Stream<Recommendation> typed(
      Node node, Map.Entry<String, String> field, Set<String> ids) {
    List<String> words = Arrays.asList(field.getValue().split("[^A-Za-z0-9-]+"));
    List<String> named = words.stream().filter(ids::contains).distinct().toList();
    boolean prose = words.stream().anyMatch(word -> !ids.contains(word) && !joins.contains(word));
    return named.isEmpty() || !prose
        ? Stream.empty()
        : Stream.of(
            new Recommendation(
                "typed-field",
                List.of(node.id().value()),
                "write the `"
                    + field.getKey()
                    + "` field of `"
                    + node.id().value()
                    + "` as the id list `"
                    + String.join(", ", named)
                    + "` and its prose apart",
                List.of(),
                EVIDENCE));
  }
}
