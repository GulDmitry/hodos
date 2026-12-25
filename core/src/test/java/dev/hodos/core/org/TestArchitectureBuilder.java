package dev.hodos.core.org;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.Map;
import java.util.TreeMap;

final class TestArchitectureBuilder {

  Span span() {
    return new Span("model/workspace.json", 5, 9);
  }

  Node container(String path, Map<String, String> fields) {
    return new Node(
        new CanonicalId("#container:" + path),
        NodeKind.CONTAINER,
        "architecture",
        span(),
        new TreeMap<>(fields));
  }
}
