package dev.hodos.core.org;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Node;

final class ContainerPaths {

  private ContainerPaths() {}

  static Edge edge(CanonicalId from, EdgeKind kind, Node to) {
    return new Edge(from, kind, to.id(), to.span(), to.id().value(), "");
  }

  static String path(Node node) {
    return path(node.id());
  }

  static String path(CanonicalId id) {
    String local = id.local().orElse("");
    return local.substring(local.indexOf(':') + 1);
  }

  static String last(String path) {
    return path.substring(path.lastIndexOf('/') + 1);
  }
}
