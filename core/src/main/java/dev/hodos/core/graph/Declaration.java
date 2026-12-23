package dev.hodos.core.graph;

public record Declaration(Node node, String namespace, String reach) {

  public String scope() {
    return node.id().scope();
  }

  public String name() {
    String local = node.id().local().orElse("");
    return local.startsWith(namespace + ":") ? local.substring(namespace.length() + 1) : local;
  }
}
