package dev.hodos.advise;

import dev.hodos.core.advise.Evidence;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.advise.Recommender;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public final class RenameCollisionRecommender implements Recommender {

  private static final Evidence EVIDENCE =
      new Evidence(
          false,
          "the rename-collision ablation of `hodos nav`; docs/research/format-profiles.md, Name"
              + " resolution, gives the direction");

  @Override
  public List<Recommendation> recommend(SpecTree tree, List<Finding> findings) {
    return IdPrefix.grouped(tree.graph().nodes()).entrySet().stream()
        .map(group -> Map.entry(group.getKey(), firstOfEachKind(group.getValue())))
        .filter(group -> group.getValue().size() > 1)
        .map(group -> renamed(group.getKey(), group.getValue()))
        .toList();
  }

  private static Recommendation renamed(String prefix, Map<NodeKind, Node> kinds) {
    return new Recommendation(
        "rename-collision",
        kinds.values().stream().map(node -> node.id().value()).toList(),
        "give `"
            + prefix
            + "` one meaning: it names "
            + kinds.keySet().stream()
                .map(kind -> kind.name().toLowerCase(Locale.ROOT).replace('_', '-'))
                .collect(Collectors.joining(" and "))
            + "; give all but one kind a new prefix",
        List.of(),
        EVIDENCE);
  }

  private static Map<NodeKind, Node> firstOfEachKind(List<Node> nodes) {
    Map<NodeKind, Node> first = new EnumMap<>(NodeKind.class);
    nodes.forEach(node -> first.putIfAbsent(node.kind(), node));
    return first;
  }
}
