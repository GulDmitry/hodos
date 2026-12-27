package dev.hodos.advise;

import dev.hodos.core.advise.Evidence;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.advise.Recommender;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class AcceptanceLinkRecommender implements Recommender {

  private static final Evidence EVIDENCE =
      new Evidence(
          false,
          "the acceptance-link ablation of `hodos nav`, settling whether a"
              + " requirement's test helps a model find it");

  // A profile reading no tests leaves nothing to link a requirement to.
  @Override
  public List<Recommendation> recommend(SpecTree tree, List<Finding> findings) {
    if (!tree.kinds().contains(NodeKind.TEST)) {
      return List.of();
    }
    Set<CanonicalId> tested =
        tree.graph().edges().stream()
            .filter(edge -> edge.kind() == EdgeKind.TESTS && edge.resolved())
            .flatMap(edge -> Stream.of(edge.from(), edge.to()))
            .collect(Collectors.toSet());
    return tree.graph().nodes().stream()
        .filter(node -> node.kind() == NodeKind.REQUIREMENT && !tested.contains(node.id()))
        .collect(
            Collectors.groupingBy(node -> node.span().file(), TreeMap::new, Collectors.toList()))
        .entrySet()
        .stream()
        .map(page -> {
          List<String> targets = new ArrayList<>(List.of(page.getKey()));
          page.getValue().stream().map(Node::id).sorted().forEach(id -> targets.add(id.value()));
          return new Recommendation(
              "acceptance-link",
              targets,
              "link each requirement of `" + page.getKey() + "` to the test that accepts it",
              List.of(),
              EVIDENCE);
        })
        .toList();
  }
}
