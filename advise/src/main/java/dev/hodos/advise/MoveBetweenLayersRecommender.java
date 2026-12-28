package dev.hodos.advise;

import dev.hodos.core.advise.Evidence;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.advise.Recommender;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.org.render.Slug;
import dev.hodos.core.port.SpecTree;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class MoveBetweenLayersRecommender implements Recommender {

  private static final Evidence EVIDENCE =
      new Evidence(
          false,
          "docs/research/organization-spec.md section 1: business and infrastructure stay two"
              + " layers; unmeasured");
  private static final Pattern NAMES =
      Pattern.compile("a business requirement names the (\\w+) `([^`]+)`; ");

  @Override
  public List<Recommendation> recommend(SpecTree tree, List<Finding> findings) {
    return findings.stream()
        .filter(finding -> "layers".equals(finding.gate()))
        .flatMap(finding -> {
          Matcher names = NAMES.matcher(finding.message());
          return names.lookingAt()
              ? Stream.of(moved(tree, finding, names.group(1), names.group(2)))
              : Stream.empty();
        })
        .toList();
  }

  private static Recommendation moved(SpecTree tree, Finding finding, String kind, String term) {
    String store = system(tree, term).map(system -> "infrastructure/" + Slug.of(system)).orElse("");
    String where =
        store.isEmpty() ? "the infrastructure store of its system" : "the store `" + store + "`";
    return new Recommendation(
        "move-between-layers",
        store.isEmpty()
            ? List.of(finding.path() + ":" + finding.line())
            : List.of(finding.path() + ":" + finding.line(), store),
        "move the sentence naming the " + kind + " `" + term + "` to " + where,
        List.of(finding.reference()),
        EVIDENCE);
  }

  private static Optional<String> system(SpecTree tree, String term) {
    return tree.graph().nodes().stream()
        .filter(node -> node.kind() == NodeKind.INSTANCE && names(node, term))
        .flatMap(instance ->
            tree.graph().edges().stream()
                .filter(edge -> edge.kind() == EdgeKind.RUNS && edge.from().equals(instance.id()))
                .map(Edge::to))
        .map(container -> container.local().orElse(container.value()))
        .map(local -> local.substring(local.indexOf(':') + 1))
        .map(path -> path.substring(0, path.indexOf('/') < 0 ? path.length() : path.indexOf('/')))
        .sorted()
        .findFirst();
  }

  private static boolean names(Node instance, String term) {
    String local = instance.id().local().orElse("");
    return List.of(local.substring(local.indexOf(':') + 1).split("/")).contains(term)
        || local.endsWith(":" + term);
  }
}
