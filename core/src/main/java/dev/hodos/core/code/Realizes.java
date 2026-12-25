package dev.hodos.core.code;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SourceMentions.SourceMention;
import java.util.List;
import java.util.TreeMap;

final class Realizes {

  private Realizes() {}

  static Edge of(SourceMention found, List<Node> nodes) {
    String local = found.namespace().isEmpty() ? found.id() : found.namespace() + ":" + found.id();
    List<Node> declaring =
        nodes.stream()
            .filter(node -> node.kind() != NodeKind.DOCUMENT)
            .filter(node ->
                node.id()
                    .local()
                    .filter(each ->
                        each.equals(local)
                            || (found.namespace().isEmpty() && each.endsWith(":" + local)))
                    .isPresent())
            .toList();
    return new Edge(
        CanonicalId.namespaced("", CodeFacts.LAYER, found.type()),
        EdgeKind.REALIZES,
        declaring.size() == 1 ? declaring.getFirst().id() : CanonicalId.namespaced("", "id", local),
        found.span(),
        found.id(),
        found.id(),
        declaring.size() == 1,
        new TreeMap<>());
  }
}
