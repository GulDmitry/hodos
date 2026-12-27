package dev.hodos.core.code;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;

final class TestRequirementBuilder {

  static Node requirement(String id) {
    return new Node(
        CanonicalId.namespaced("specs/shop.md", "requirement", id),
        NodeKind.REQUIREMENT,
        "spec",
        new Span("specs/shop.md", 3, 9));
  }
}
