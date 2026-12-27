package dev.hodos.core.org;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * Joins the architecture model to the mounted repositories: a repository owns the container whose
 * {@code url} or {@code repository} property names its remote, else the one its mount's module
 * names; a container is part of the context its group or one of its components names, else the one
 * {@code org.contexts} lists it under.
 */
public final class Ownership {

  public static final String URL = "url";
  public static final String GROUP = "group";
  public static final String REPO_PROPERTY = "property.repository";
  public static final String STORE = "store";
  public static final String REASON = "reason";
  public static final String UNOWNED = "unowned-container";

  private final Organization organization;
  private final List<Node> nodes = new ArrayList<>();
  private final List<Edge> edges = new ArrayList<>();
  private final List<Diagnostic> diagnostics = new ArrayList<>();
  private final ContextMemberships memberships;

  public Ownership(Organization organization) {
    this.organization = organization;
    this.memberships = new ContextMemberships(organization, edges);
  }

  public Fragment join() {
    List<Node> containers =
        organization.architecture().nodes().stream()
            .filter(node -> node.kind() == NodeKind.CONTAINER)
            .toList();
    organization.mounts().forEach(mount -> nodes.add(repository(mount)));
    containers.forEach(this::own);
    containers.forEach(memberships::of);
    nodes.addAll(memberships.contexts());
    return new Fragment(nodes, edges, diagnostics);
  }

  private void own(Node container) {
    Optional<Mount> owner =
        organization.mounts().stream().filter(mount -> names(container, mount)).findFirst();
    if (owner.isPresent()) {
      edges.add(ContainerPaths.edge(repositoryId(owner.get()), EdgeKind.OWNS, container));
    } else {
      diagnostics.add(new Diagnostic(UNOWNED, container.id().value(), List.of(container.span())));
    }
  }

  private static boolean names(Node container, Mount mount) {
    return namesRemote(container, mount)
        || mount.module().filter(module -> isNamedBy(container, module)).isPresent();
  }

  private static boolean namesRemote(Node container, Mount mount) {
    Map<String, String> fields = container.fields();
    return mount.remote().isPresent()
        && Stream.of(URL, REPO_PROPERTY)
            .map(fields::get)
            .filter(Objects::nonNull)
            .map(Remote::normalised)
            .anyMatch(mount.remote().get()::equals);
  }

  private static boolean isNamedBy(Node container, String module) {
    String path = ContainerPaths.path(container);
    return path.equals(module) || path.endsWith("/" + module);
  }

  private static Node repository(Mount mount) {
    SortedMap<String, String> fields = new TreeMap<>(Map.of(URL, mount.remote().orElse("")));
    mount.reason().ifPresent(reason -> fields.put(REASON, reason));
    return new Node(
        repositoryId(mount),
        NodeKind.REPOSITORY,
        "architecture",
        new Span(mount.path(), 1, 1),
        fields);
  }

  private static CanonicalId repositoryId(Mount mount) {
    return repositoryId(mount.id());
  }

  public static CanonicalId repositoryId(String mount) {
    return CanonicalId.namespaced("", NodeKind.REPOSITORY.label(), mount);
  }
}
