package dev.hodos.adapter.profile.manifest;

import dev.hodos.core.graph.Declaration;
import dev.hodos.core.graph.Diagnostic;
import java.util.List;
import java.util.Optional;

public final class RangeOwners {

  public List<Diagnostic> diagnostics(List<Prefix> prefixes, List<Declaration> declarations) {
    return declarations.stream()
        .flatMap(declaration -> outside(declaration, prefixes).stream())
        .toList();
  }

  private static Optional<Diagnostic> outside(Declaration declaration, List<Prefix> prefixes) {
    return prefixes.stream()
        .filter(prefix ->
            prefix.owns(
                declaration.namespace(), declaration.node().span().file(), declaration.name()))
        .flatMap(prefix -> prefix.owner().stream())
        .findFirst()
        .filter(owner -> !owner.equals(declaration.node().span().file()))
        .map(owner ->
            new Diagnostic(
                "range-owner",
                declaration.name() + " is owned by " + owner,
                List.of(declaration.node().span())));
  }
}
