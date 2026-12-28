package dev.hodos.advise;

import dev.hodos.core.advise.Evidence;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.advise.Recommender;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public final class IntentCoverageRecommender implements Recommender {

  private static final String FACTS = "facts.md";
  private static final Evidence EVIDENCE =
      new Evidence(
          false,
          "docs/research/organization-spec.md: the share of facts a requirement specifies;"
              + " unmeasured, no threshold is claimed");

  @Override
  public List<Recommendation> recommend(SpecTree tree, List<Finding> findings) {
    return tree.graph().nodes().stream()
        .filter(node -> node.kind() == NodeKind.CAPABILITY)
        .flatMap(capability -> advise(tree, capability).stream())
        .toList();
  }

  private static Optional<Recommendation> advise(SpecTree tree, Node capability) {
    String file = capability.span().file();
    String folder = file.substring(0, file.lastIndexOf('/') + 1);
    List<Node> facts = FactRows.on(tree, folder + FACTS);
    Set<String> specified =
        tree.graph().edges().stream()
            .filter(edge -> edge.kind() == EdgeKind.SPECIFIES)
            .filter(edge -> edge.span().file().startsWith(folder))
            .map(edge -> edge.to().value())
            .collect(Collectors.toSet());
    long open = facts.stream().filter(fact -> !specified.contains(fact.id().value())).count();
    return Optional.of(open)
        .filter(count -> count > 0)
        .map(count -> uncovered(count, capability, file, folder, facts.size()));
  }

  private static Recommendation uncovered(
      long count, Node capability, String file, String folder, int facts) {
    return new Recommendation(
        "intent-coverage",
        List.of(file, folder + FACTS),
        "write requirements specifying the "
            + count
            + " of "
            + facts
            + " facts of `"
            + capability.id().value()
            + "` that no requirement specifies",
        List.of(),
        EVIDENCE);
  }
}
