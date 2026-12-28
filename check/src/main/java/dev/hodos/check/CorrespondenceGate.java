package dev.hodos.check;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.gate.TreeGate;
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
import java.util.Optional;
import java.util.Set;

/**
 * The architecture model and the mounted code agree: every container that holds code has a mount,
 * every mount an owner, every instance a container, every declared context a container.
 */
public final class CorrespondenceGate implements TreeGate {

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
  public String reason() {
    return "it compares code containers, mounts and instances with one another";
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
    Set<CanonicalId> owners = new HashSet<>();
    graph.edges().stream()
        .filter(edge -> edge.kind() == EdgeKind.OWNS)
        .forEach(edge -> owners.add(edge.from()));
    Set<CanonicalId> contexts = targets(graph, EdgeKind.PART_OF);
    List<Finding> found = new ArrayList<>();
    for (Node node : graph.nodes()) {
      mismatch(node, graph, owned, owners, held)
          .ifPresent(message -> found.add(finding(node.span(), message)));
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

  private static Optional<String> mismatch(
      Node node,
      Graph graph,
      Set<CanonicalId> owned,
      Set<CanonicalId> owners,
      Set<CanonicalId> held) {
    return switch (node.kind()) {
      case CONTAINER ->
          unowned(node, owned)
              ? Optional.of("container `" + name(node) + "` holds code, and no mount owns it")
              : Optional.empty();
      case REPOSITORY ->
          ownerless(node, owners)
              ? Optional.of("mount `" + name(node) + "` is owned by no container of the model")
              : Optional.empty();
      case INSTANCE ->
          runsNothing(node, graph, held)
              ? Optional.of("instance `" + name(node) + "` runs no container the model holds")
              : Optional.empty();
      default -> Optional.empty();
    };
  }

  private static boolean ownerless(Node repository, Set<CanonicalId> owners) {
    return !owners.contains(repository.id()) && !repository.fields().containsKey(Ownership.REASON);
  }

  private static boolean unowned(Node container, Set<CanonicalId> owned) {
    return !owned.contains(container.id())
        && !Containers.dataStore(container)
        && !Containers.external(container);
  }

  private static boolean runsNothing(Node instance, Graph graph, Set<CanonicalId> held) {
    return graph.edges().stream()
        .noneMatch(edge ->
            edge.kind() == EdgeKind.RUNS
                && edge.from().equals(instance.id())
                && edge.resolved()
                && held.contains(edge.to()));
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
