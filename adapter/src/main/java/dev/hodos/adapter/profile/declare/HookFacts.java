package dev.hodos.adapter.profile.declare;

import dev.hodos.adapter.profile.manifest.ManifestFacts;
import dev.hodos.adapter.profile.manifest.RangeOwners;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Declarations;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Node;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** The facts of declared pages: their nodes, their hooked edges checked against {@code exists}. */
final class HookFacts {

  private final RangeOwners owners = new RangeOwners();

  /** The facts of a whole tree: an edge resolves when both its ends are nodes of the tree. */
  Fragment ofTree(List<Declared> files, ManifestFacts manifests) {
    Set<CanonicalId> ids =
        files.stream()
            .flatMap(file -> file.nodes().stream())
            .map(Node::id)
            .collect(Collectors.toSet());
    return of(files, manifests, ids::contains);
  }

  /** The facts of pages read alone: an edge resolves when {@code lookup} declares both its ends. */
  Fragment against(List<Declared> files, ManifestFacts manifests, Declarations lookup) {
    return of(files, manifests, id -> lookup.declares(id.value()));
  }

  private Fragment of(
      List<Declared> files, ManifestFacts manifests, Predicate<CanonicalId> exists) {
    List<Edge> hooked = files.stream().flatMap(file -> file.hooked().edges().stream()).toList();
    return new Fragment(
        files.stream().flatMap(file -> file.nodes().stream()).toList(),
        hooked.stream().map(edge -> checked(edge, exists)).toList(),
        Stream.of(
                owners
                    .diagnostics(
                        manifests.prefixes(),
                        files.stream().flatMap(file -> file.declarations().stream()).toList())
                    .stream(),
                files.stream().flatMap(file -> file.hooked().diagnostics().stream()),
                hooked.stream()
                    .filter(edge ->
                        !(edge.declares() && exists.test(edge.from())) && !joins(edge, exists))
                    .map(edge ->
                        new Diagnostic(
                            "dangling-reference", edge.reference(), List.of(edge.span()))))
            .flatMap(each -> each)
            .toList());
  }

  private static Edge checked(Edge edge, Predicate<CanonicalId> ids) {
    return joins(edge, ids)
        ? edge
        : new Edge(
            edge.from(),
            edge.kind(),
            edge.to(),
            edge.span(),
            edge.reference(),
            edge.text(),
            false,
            edge.attributes());
  }

  private static boolean joins(Edge edge, Predicate<CanonicalId> ids) {
    return ids.test(edge.from()) && ids.test(edge.to());
  }
}
