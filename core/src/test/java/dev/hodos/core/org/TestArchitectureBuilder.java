package dev.hodos.core.org;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.ArrayList;
import java.util.List;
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

  Fragment joinedWithCartOf(Node owner, Node... others) {
    Node cart =
        new Node(
            new CanonicalId("#component:shop/web/cart"),
            NodeKind.COMPONENT,
            "architecture",
            span());
    Edge partOf = new Edge(cart.id(), EdgeKind.PART_OF, owner.id(), span(), "", "");
    List<Node> nodes = new ArrayList<>(List.of(owner));
    nodes.addAll(List.of(others));
    nodes.add(cart);
    return new Ownership(
            new Organization(new Graph(nodes, List.of(partOf), List.of()), List.of(), List.of()))
        .join();
  }
}
