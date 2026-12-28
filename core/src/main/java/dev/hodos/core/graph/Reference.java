package dev.hodos.core.graph;

import java.util.Optional;

public record Reference(
    CanonicalId from,
    EdgeKind kind,
    String namespace,
    String scope,
    Optional<String> qualifier,
    String name,
    Span span,
    String text) {

  public Reference as(EdgeKind edge) {
    return new Reference(from, edge, namespace, scope, qualifier, name, span, text);
  }

  public String written() {
    return qualifier.map(written -> written + " " + name).orElse(name);
  }
}
