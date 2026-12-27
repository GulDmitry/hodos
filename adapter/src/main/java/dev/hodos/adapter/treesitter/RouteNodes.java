package dev.hodos.adapter.treesitter;

import dev.hodos.adapter.treesitter.QueryRun.Hit;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.SortedMap;
import java.util.TreeMap;

final class RouteNodes {

  private RouteNodes() {}

  static Node operation(String verb, String path, Span span, boolean resolved, String framework) {
    SortedMap<String, String> fields = new TreeMap<>();
    fields.put("verb", verb);
    fields.put("path", path);
    fields.put("framework", framework);
    if (!resolved) {
      fields.put("unresolved", "true");
    }
    return new Node(id(verb + " " + path), NodeKind.OPERATION, PhpRoutes.LAYER, span, fields);
  }

  static String path(Hit hit) {
    return hit.match().first("path").orElseThrow().text();
  }

  static CanonicalId id(String word) {
    return CanonicalId.namespaced("", NodeKind.OPERATION.label(), PhpRoutes.LAYER + ":" + word);
  }
}
