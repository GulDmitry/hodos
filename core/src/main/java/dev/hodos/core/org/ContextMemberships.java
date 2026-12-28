package dev.hodos.core.org;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.tree.Glob;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;

/** Puts each container into the contexts its group or components name, else the configured ones. */
final class ContextMemberships {

  private final Organization organization;
  private final List<Edge> edges;
  private final SortedMap<String, Node> contexts = new TreeMap<>();

  ContextMemberships(Organization organization, List<Edge> edges) {
    this.organization = organization;
    this.edges = edges;
  }

  Collection<Node> contexts() {
    return contexts.values();
  }

  void of(Node container) {
    List<String> named = new ArrayList<>();
    Optional.ofNullable(container.fields().get(Ownership.GROUP)).ifPresent(named::add);
    organization.architecture().edges().stream()
        .filter(edge -> edge.kind() == EdgeKind.PART_OF && edge.to().equals(container.id()))
        .map(edge -> ContainerPaths.path(edge.from()))
        .map(ContainerPaths::last)
        .forEach(named::add);
    if (named.isEmpty()) {
      organization.contexts().stream()
          .filter(context -> context.globs().stream().anyMatch(glob -> matches(glob, container)))
          .map(Context::name)
          .forEach(named::add);
    }
    named.forEach(name -> {
      Node context = context(name, container.span());
      edges.add(ContainerPaths.edge(container.id(), EdgeKind.PART_OF, context));
    });
  }

  private static boolean matches(String glob, Node container) {
    Glob matcher = new Glob(glob);
    String path = ContainerPaths.path(container);
    return matcher.matches(path) || matcher.matches(ContainerPaths.last(path));
  }

  private Node context(String name, Span span) {
    return contexts.computeIfAbsent(
        name,
        key ->
            new Node(
                CanonicalId.namespaced("", NodeKind.CONTEXT.label(), key),
                NodeKind.CONTEXT,
                "architecture",
                span,
                new TreeMap<>(Map.of(Ownership.STORE, Store.BUSINESS.label()))));
  }
}
