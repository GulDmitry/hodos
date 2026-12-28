package dev.hodos.core.graph;

import java.util.Optional;

public record Declaration(Node node, String namespace, String reach, Optional<String> alias) {

  public Declaration(Node node, String namespace, String reach) {
    this(node, namespace, reach, Optional.empty());
  }

  public String scope() {
    return node.id().scope();
  }

  public String name() {
    return alias.orElseGet(() -> {
      String local = node.id().local().orElse("");
      return local.startsWith(namespace + ":") ? local.substring(namespace.length() + 1) : local;
    });
  }
}
