package dev.hodos.core.graph;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

public final class Resolver {

  private final ScopeGraph graph;

  public Resolver(ScopeGraph graph) {
    this.graph = graph;
  }

  public Resolution resolve(Reference reference) {
    return new Resolution(
        reference,
        reference
            .qualifier()
            .map(qualifier ->
                graph.aliased(qualifier).stream()
                    .flatMap(scope ->
                        graph
                            .inside(
                                scope, reference.scope(), reference.namespace(), reference.name())
                            .stream())
                    .toList())
            .orElseGet(
                () -> graph.visible(reference.scope(), reference.namespace(), reference.name())));
  }

  public Fragment resolve(List<Reference> references) {
    List<Resolution> resolutions = references.stream().map(this::resolve).toList();
    return new Fragment(
        List.of(),
        resolutions.stream()
            .map(resolution -> resolution.edge(Collections.emptySortedMap()))
            .toList(),
        resolutions.stream().map(Resolution::diagnostic).flatMap(Optional::stream).toList());
  }
}
