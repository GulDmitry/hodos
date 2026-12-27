package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.gate.TreeGate;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.Glob;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public final class ReachableGate implements TreeGate {

  private static final String ID = "reachable";

  private final List<String> roots;
  private final Depths depths;

  public ReachableGate(List<String> roots, SiteRoutes routes) {
    this.roots = List.copyOf(roots);
    this.depths = new Depths(routes);
  }

  @Override
  public String id() {
    return ID;
  }

  @Override
  public String reason() {
    return "it follows links from the roots across pages";
  }

  @Override
  public GateResult run(SpecTree tree) {
    Graph graph = tree.graph();
    Set<String> documents = Depths.documents(graph);
    Set<String> reached =
        Depths.walk(depths.next(tree, documents), Depths.matching(roots, documents)).keySet();
    List<String> notices = new ArrayList<>();
    roots.stream()
        .filter(root -> documents.stream().noneMatch(new Glob(root)::matches))
        .forEach(root -> notices.add("root `" + root + "` matches no document of the tree"));
    if (!tree.kinds().contains(NodeKind.REQUIREMENT)) {
      notices.add("the profile gives no requirements, so only documents were checked for reach");
    }
    Stream<Finding> pages =
        documents.stream()
            .filter(document -> !reached.contains(document))
            .map(document ->
                new Finding(
                    ID,
                    document,
                    1,
                    "document `" + document + "` is linked from no document a root reaches"));
    Stream<Finding> requirements =
        graph.nodes().stream()
            .filter(node -> node.kind() == NodeKind.REQUIREMENT)
            .filter(node -> !reached.contains(node.span().file()))
            .map(node ->
                new Finding(
                    ID,
                    node.span().file(),
                    node.span().firstLine(),
                    "requirement `"
                        + node.id().value()
                        + "` is linked or mentioned from no document a root reaches"));
    return new GateResult(
        Stream.concat(pages, requirements)
            .sorted(Comparator.comparing(Finding::path).thenComparingInt(Finding::line))
            .toList(),
        notices);
  }
}
