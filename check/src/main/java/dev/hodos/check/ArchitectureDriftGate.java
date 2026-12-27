package dev.hodos.check;

import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.model.Finding;
import dev.hodos.core.org.render.CallEdges;
import dev.hodos.core.port.SpecTree;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * The model's relationships between containers and the calls and queues the code holds between them
 * agree, whichever way each points. A relationship to a data store or an external system is not
 * judged: the code gives no call for it, and nor is one between containers a mount does not hold.
 * Advisory until its precision is measured, unless set gating.
 */
public final class ArchitectureDriftGate implements Gate {

  private static final String ID = "architecture";

  private final boolean gating;

  public ArchitectureDriftGate(boolean gating) {
    this.gating = gating;
  }

  @Override
  public String id() {
    return ID;
  }

  @Override
  public GateResult run(SpecTree tree) {
    Graph graph = tree.graph();
    Map<CanonicalId, Node> containers = new HashMap<>();
    graph.nodes().stream()
        .filter(node -> node.kind() == NodeKind.CONTAINER)
        .forEach(node -> containers.put(node.id(), node));
    if (containers.isEmpty()) {
      return new GateResult(
          List.of(),
          List.of("the tree holds no architecture model, so no relationship was judged"));
    }
    List<Edge> calls = CallEdges.of(graph).edges();
    Set<CanonicalId> held = new HashSet<>();
    graph.edges().stream()
        .filter(edge -> edge.kind() == EdgeKind.OWNS)
        .forEach(edge -> held.add(edge.to()));
    List<Edge> relationships =
        graph.edges().stream()
            .filter(edge -> edge.kind() == EdgeKind.DEPENDS_ON)
            .filter(
                edge -> containers.containsKey(edge.from()) && containers.containsKey(edge.to()))
            .filter(edge -> held.contains(edge.from()) && held.contains(edge.to()))
            .toList();
    Set<Pair> called = pairs(calls);
    Set<Pair> related = pairs(relationships);
    List<Finding> found = new ArrayList<>();
    Set<Pair> said = new HashSet<>();
    for (Edge call : calls) {
      if (!related.contains(Pair.of(call)) && said.add(Pair.of(call))) {
        found.add(
            finding(
                call,
                "`"
                    + name(call.from())
                    + "` calls `"
                    + name(call.to())
                    + "` (`"
                    + call.text()
                    + "`), and the model holds no relationship between them"));
      }
    }
    for (Edge relationship : relationships) {
      Node from = Objects.requireNonNull(containers.get(relationship.from()));
      Node to = Objects.requireNonNull(containers.get(relationship.to()));
      boolean judged =
          !Containers.dataStore(from)
              && !Containers.dataStore(to)
              && !Containers.external(from)
              && !Containers.external(to);
      if (judged && !called.contains(Pair.of(relationship)) && said.add(Pair.of(relationship))) {
        found.add(
            finding(
                relationship,
                "relationship from `"
                    + name(relationship.from())
                    + "` to `"
                    + name(relationship.to())
                    + "`: no call, queue or shared store of the code supports it"));
      }
    }
    found.sort(Comparator.comparing(Finding::path).thenComparingInt(Finding::line));
    return GateResult.of(found);
  }

  private Finding finding(Edge edge, String message) {
    Finding finding = new Finding(ID, edge.span().file(), edge.span().firstLine(), message);
    return gating ? finding : finding.asAdvisory();
  }

  private static Set<Pair> pairs(List<Edge> edges) {
    Set<Pair> pairs = new HashSet<>();
    edges.forEach(edge -> pairs.add(Pair.of(edge)));
    return pairs;
  }

  private static String name(CanonicalId id) {
    String local = id.local().orElse(id.value());
    return local.substring(local.indexOf(':') + 1);
  }

  private record Pair(CanonicalId low, CanonicalId high) {

    static Pair of(Edge edge) {
      return edge.from().compareTo(edge.to()) <= 0
          ? new Pair(edge.from(), edge.to())
          : new Pair(edge.to(), edge.from());
    }
  }
}
