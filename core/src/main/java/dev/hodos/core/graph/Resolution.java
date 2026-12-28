package dev.hodos.core.graph;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.SortedMap;
import java.util.stream.Stream;

public record Resolution(Reference reference, List<Declaration> bound) {

  public Resolution {
    bound =
        bound.stream()
            .sorted(
                Comparator.comparing((Declaration declaration) -> declaration.node().id())
                    .thenComparing(declaration -> declaration.node().span()))
            .toList();
  }

  public boolean resolved() {
    return bound.size() == 1;
  }

  public Edge edge(SortedMap<String, String> attributes) {
    CanonicalId to =
        resolved()
            ? bound.getFirst().node().id()
            : CanonicalId.namespaced(reference.scope(), reference.namespace(), reference.name());
    return new Edge(
        reference.from(),
        reference.kind(),
        to,
        reference.span(),
        reference.name(),
        reference.text(),
        resolved(),
        attributes);
  }

  public Optional<Diagnostic> diagnostic() {
    if (bound.isEmpty()) {
      return Optional.of(
          new Diagnostic("dangling-reference", reference.written(), List.of(reference.span())));
    }
    if (resolved()) {
      return Optional.empty();
    }
    return Optional.of(
        new Diagnostic(
            "ambiguous-reference",
            reference.written(),
            Stream.concat(
                    Stream.of(reference.span()),
                    bound.stream().map(declaration -> declaration.node().span()))
                .toList()));
  }
}
