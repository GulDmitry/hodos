package dev.hodos.core.org.render;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.Map;
import java.util.TreeMap;

final class TestEntityFactBuilder {

  Node fact(String file, Map<String, String> fields) {
    return new Node(
        new CanonicalId("#entity:Order"),
        NodeKind.ENTITY,
        "code",
        new Span(file, 1, 1),
        new TreeMap<>(fields));
  }
}
