package dev.hodos.advise;

import dev.hodos.core.advise.Evidence;
import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.advise.Recommender;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.graph.Node;
import dev.hodos.core.port.SpecTree;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.Collectors;

public final class DeclareLocalScopeRecommender implements Recommender {

  private static final Evidence EVIDENCE =
      new Evidence(
          false,
          "the declare-local-scope ablation of `hodos nav`; docs/research/format-profiles.md, Name"
              + " resolution, gives the direction");

  @Override
  public List<Recommendation> recommend(SpecTree tree, List<Finding> findings) {
    Map<String, Node> nodes =
        tree.graph().nodes().stream()
            .collect(Collectors.toMap(node -> node.id().value(), node -> node, (one, _) -> one));
    Set<String> crossed =
        tree.graph().edges().stream()
            .filter(edge -> edge.resolved() && nodes.containsKey(edge.to().value()))
            .map(edge -> Map.entry(edge.span().file(), nodes.get(edge.to().value())))
            .filter(edge -> !edge.getKey().equals(edge.getValue().span().file()))
            .flatMap(edge -> IdPrefix.of(edge.getValue()).stream())
            .collect(Collectors.toSet());
    return IdPrefix.grouped(tree.graph().nodes()).entrySet().stream()
        .filter(group ->
            repeated(group.getValue())
                && !crossed.contains(group.getKey())
                && !group.getValue().stream().allMatch(DeclareLocalScopeRecommender::filePrivate))
        .map(group -> local(group.getKey(), group.getValue()))
        .toList();
  }

  private static Recommendation local(String prefix, List<Node> nodes) {
    SortedSet<String> files =
        nodes.stream()
            .map(node -> node.span().file())
            .collect(Collectors.toCollection(TreeSet::new));
    return new Recommendation(
        "declare-local-scope",
        List.copyOf(files),
        "declare `"
            + prefix
            + "` private to its file: "
            + files.size()
            + " files each declare their own `"
            + prefix
            + "` ids and none mentions another's",
        List.of(),
        EVIDENCE);
  }

  // A namespaced id whose declaring scope is its own file is already private to it.
  private static boolean filePrivate(Node node) {
    return node.id().local().filter(local -> local.contains(":")).isPresent()
        && node.id().scope().equals(node.span().file());
  }

  private static boolean repeated(List<Node> nodes) {
    Set<String> seen = new TreeSet<>();
    return nodes.stream().map(node -> node.id().local().orElse("")).anyMatch(id -> !seen.add(id));
  }
}
