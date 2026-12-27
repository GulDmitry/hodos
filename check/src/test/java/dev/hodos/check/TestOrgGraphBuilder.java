package dev.hodos.check;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.Map;
import java.util.TreeMap;

final class TestOrgGraphBuilder {

  private final dev.hodos.core.org.render.TestOrgGraphBuilder base;

  TestOrgGraphBuilder() {
    this(new dev.hodos.core.org.render.TestOrgGraphBuilder());
  }

  TestOrgGraphBuilder(dev.hodos.core.org.render.TestOrgGraphBuilder base) {
    this.base = base;
  }

  TestOrgGraphBuilder container(String repository, String name, String context) {
    base.container(repository, name, context);
    return this;
  }

  TestOrgGraphBuilder unowned(String name, String tags) {
    base.with(
        new Node(
            CanonicalId.namespaced("", NodeKind.CONTAINER.label(), "Shop/" + name),
            NodeKind.CONTAINER,
            "architecture",
            new Span("model/workspace.json", 5, 7),
            new TreeMap<>(Map.of("tags", tags))));
    return this;
  }

  TestOrgGraphBuilder repository(String name) {
    base.with(
        new Node(
            CanonicalId.namespaced("", NodeKind.REPOSITORY.label(), name),
            NodeKind.REPOSITORY,
            "architecture",
            new Span(name, 1, 1)));
    return this;
  }

  TestOrgGraphBuilder repository(String name, String reason) {
    base.with(
        new Node(
            CanonicalId.namespaced("", NodeKind.REPOSITORY.label(), name),
            NodeKind.REPOSITORY,
            "architecture",
            new Span(name, 1, 1),
            new TreeMap<>(Map.of("reason", reason))));
    return this;
  }

  TestOrgGraphBuilder instance(String path, String container) {
    Span model = new Span("model/workspace.json", 20, 22);
    CanonicalId instance = CanonicalId.namespaced("", NodeKind.INSTANCE.label(), path);
    base.with(new Node(instance, NodeKind.INSTANCE, "architecture", model));
    if (container != null) {
      CanonicalId target = CanonicalId.namespaced("", NodeKind.CONTAINER.label(), container);
      base.with(new Edge(instance, EdgeKind.RUNS, target, model, target.value(), ""));
    }
    return this;
  }

  TestOrgGraphBuilder relationship(String from, String to) {
    CanonicalId target = CanonicalId.namespaced("", NodeKind.CONTAINER.label(), to);
    base.with(
        new Edge(
            CanonicalId.namespaced("", NodeKind.CONTAINER.label(), from),
            EdgeKind.DEPENDS_ON,
            target,
            new Span("model/workspace.json", 30, 32),
            target.value(),
            ""));
    return this;
  }

  TestOrgGraphBuilder placing() {
    return container("shop-api", "Api", "Checkout").operation("shop-api", "Place");
  }

  TestOrgGraphBuilder operation(String repository, String name) {
    base.operation(repository, name, "Order");
    return this;
  }

  TestOrgGraphBuilder publishing(String repository, String name, String queue) {
    base.publishing(repository, name, queue);
    return this;
  }

  TestOrgSpecBuilder specs() {
    return new TestOrgSpecBuilder(base);
  }

  Graph build() {
    return base.build();
  }
}
