package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.org.Context;
import dev.hodos.core.org.Ownership;
import dev.hodos.core.port.SpecTree;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The architecture model and the mounted code agree: every container that holds code has a mount,
 * every mount an owner, every instance a container, every declared context a container.
 */
public final class CorrespondenceGate implements Gate {

  private static final String ID = "correspondence";

  private final List<Context> declared;

  public CorrespondenceGate(List<Context> declared) {
    this.declared = List.copyOf(declared);
  }

  @Override
  public String id() {
    return ID;
  }

  @Override
  public GateResult run(SpecTree tree) {
    Graph graph = tree.graph();
    if (graph.nodes().stream().noneMatch(node -> node.kind() == NodeKind.CONTAINER)) {
      return new GateResult(
          List.of(),
          List.of("the tree holds no architecture model, so no container was matched to a mount"));
    }
    Set<CanonicalId> owned = targets(graph, EdgeKind.OWNS);
    Set<CanonicalId> held = new HashSet<>();
    graph.nodes().forEach(node -> held.add(node.id()));
    Set<CanonicalId> hasOwner = new HashSet<>();
    graph.edges().stream()
        .filter(edge -> edge.kind() == EdgeKind.OWNS)
        .forEach(edge -> hasOwner.add(edge.from()));
    Set<CanonicalId> contexts = targets(graph, EdgeKind.PART_OF);
    List<Finding> found = new ArrayList<>();
    for (Node node : graph.nodes()) {
      switch (node.kind()) {
        case CONTAINER -> {
          if (!owned.contains(node.id())
              && !Containers.dataStore(node)
              && !Containers.external(node)) {
            found.add(
                finding(
                    node.span(),
                    "container `" + name(node) + "` holds code, and no mount owns it"));
          }
        }
        case REPOSITORY -> {
          if (!hasOwner.contains(node.id()) && !node.fields().containsKey(Ownership.REASON)) {
            found.add(
                finding(
                    node.span(),
                    "mount `" + name(node) + "` is owned by no container of the model"));
          }
        }
        case INSTANCE -> {
          boolean runs =
              graph.edges().stream()
                  .anyMatch(edge ->
                      edge.kind() == EdgeKind.RUNS
                          && edge.from().equals(node.id())
                          && edge.resolved()
                          && held.contains(edge.to()));
          if (!runs) {
            found.add(
                finding(
                    node.span(),
                    "instance `" + name(node) + "` runs no container the model holds"));
          }
        }
        default -> {}
      }
    }
    declared.stream()
        .filter(context ->
            !contexts.contains(
                CanonicalId.namespaced("", NodeKind.CONTEXT.label(), context.name())))
        .forEach(context ->
            found.add(
                finding(
                    new Span("hodos.yml", 1, 1),
                    "context `" + context.name() + "` owns no container")));
    found.sort(Comparator.comparing(Finding::path).thenComparingInt(Finding::line));
    return GateResult.of(found);
  }

  private static Set<CanonicalId> targets(Graph graph, EdgeKind kind) {
    Set<CanonicalId> targets = new HashSet<>();
    graph.edges().stream().filter(edge -> edge.kind() == kind).map(Edge::to).forEach(targets::add);
    return targets;
  }

  private static Finding finding(Span span, String message) {
    return new Finding(ID, span.file(), span.firstLine(), message);
  }

  private static String name(Node node) {
    String local = node.id().local().orElse(node.id().value());
    return local.substring(local.indexOf(':') + 1);
  }
}
