package dev.hodos.check;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Span;
import java.util.TreeMap;

final class TestLayerEdgesBuilder {

  Edge unresolved(String from, Span span, String to, String reference) {
    return new Edge(
        new CanonicalId(from),
        EdgeKind.SPECIFIES,
        new CanonicalId(to),
        span,
        reference,
        reference,
        false,
        new TreeMap<>());
  }

  Edge removes(String change, Span span, String requirement, String heading) {
    return new Edge(
            new CanonicalId(change),
            EdgeKind.SPECIFIES,
            new CanonicalId(requirement),
            span,
            "Requirement: " + heading,
            heading)
        .attributed(Edge.REMOVES, "true");
  }
}
