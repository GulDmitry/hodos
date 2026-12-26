package dev.hodos.core.org.render;

import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.layer.FieldFact;

/** A node a layer read from code or a contract, as one row of a fact page. */
public record Fact(
    String id, NodeKind kind, String name, String path, String summary, String aggregate) {

  public static final String DESCRIPTION = "description";

  Fact withSummary(String text) {
    return new Fact(id, kind, name, path, text, aggregate);
  }

  static Fact of(Node node, String aggregate) {
    String local = node.id().local().orElse(node.id().value());
    return new Fact(
        node.id().value(),
        node.kind(),
        node.fields().getOrDefault(FieldFact.DISPLAY, local.substring(local.indexOf(':') + 1)),
        node.span().file(),
        node.fields().getOrDefault(DESCRIPTION, ""),
        aggregate);
  }
}
