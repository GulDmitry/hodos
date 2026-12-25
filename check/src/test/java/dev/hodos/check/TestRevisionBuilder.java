package dev.hodos.check;

import dev.hodos.core.change.Revision;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import java.util.Map;
import java.util.Set;

final class TestRevisionBuilder {

  private final Node node;
  private final Edge edge;

  TestRevisionBuilder(Node node, Edge edge) {
    this.node = node;
    this.edge = edge;
  }

  FakeSpecTree tree(String shall) {
    return new FakeSpecTree(
        new TestGraphBuilder().node(node.id(), node.kind(), node.span()).edge(edge).build(),
        Set.of(),
        Set.of(NodeKind.REQUIREMENT),
        Map.of(),
        Map.of(node.span().file(), "### Requirement: Charge\nThe system SHALL " + shall + ".\n"));
  }

  Revision revision(String shall, Map<String, String> symbols) {
    return new Revision(tree(shall), new FakeSymbols(symbols));
  }
}
