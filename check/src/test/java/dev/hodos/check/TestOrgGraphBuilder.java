package dev.hodos.check;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.org.render.Limits;
import dev.hodos.core.org.render.OrgPages;
import dev.hodos.core.org.render.Page;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

final class TestOrgGraphBuilder {

  static final Limits LIMITS = new Limits(200, 400, 1000, 20);

  private final Map<String, Node> nodes = new LinkedHashMap<>();
  private final Map<String, String> texts = new HashMap<>();
  private final List<Edge> edges = new ArrayList<>();

  TestOrgGraphBuilder container(String repository, String name, String context) {
    Span model = new Span("model/workspace.json", 1, 1);
    CanonicalId container = id(NodeKind.CONTAINER, "Shop/" + name);
    put(new Node(container, NodeKind.CONTAINER, "architecture", model));
    put(
        new Node(
            id(NodeKind.REPOSITORY, repository),
            NodeKind.REPOSITORY,
            "architecture",
            new Span(repository, 1, 1)));
    edges.add(edge(id(NodeKind.REPOSITORY, repository), EdgeKind.OWNS, container, model));
    put(new Node(id(NodeKind.CONTEXT, context), NodeKind.CONTEXT, "architecture", model));
    edges.add(edge(container, EdgeKind.PART_OF, id(NodeKind.CONTEXT, context), model));
    return this;
  }

  TestOrgGraphBuilder unowned(String name, String tags) {
    put(
        new Node(
            id(NodeKind.CONTAINER, "Shop/" + name),
            NodeKind.CONTAINER,
            "architecture",
            new Span("model/workspace.json", 5, 7),
            new TreeMap<>(Map.of("tags", tags))));
    return this;
  }

  TestOrgGraphBuilder repository(String name) {
    put(
        new Node(
            id(NodeKind.REPOSITORY, name),
            NodeKind.REPOSITORY,
            "architecture",
            new Span(name, 1, 1)));
    return this;
  }

  TestOrgGraphBuilder repository(String name, String reason) {
    put(
        new Node(
            id(NodeKind.REPOSITORY, name),
            NodeKind.REPOSITORY,
            "architecture",
            new Span(name, 1, 1),
            new TreeMap<>(Map.of("reason", reason))));
    return this;
  }

  TestOrgGraphBuilder instance(String path, String container) {
    Span model = new Span("model/workspace.json", 20, 22);
    CanonicalId instance = id(NodeKind.INSTANCE, path);
    put(new Node(instance, NodeKind.INSTANCE, "architecture", model));
    if (container != null) {
      edges.add(edge(instance, EdgeKind.RUNS, id(NodeKind.CONTAINER, container), model));
    }
    return this;
  }

  TestOrgGraphBuilder relationship(String from, String to) {
    edges.add(
        edge(
            id(NodeKind.CONTAINER, from),
            EdgeKind.DEPENDS_ON,
            id(NodeKind.CONTAINER, to),
            new Span("model/workspace.json", 30, 32)));
    return this;
  }

  TestOrgGraphBuilder entity(String repository, String name) {
    return fact(NodeKind.ENTITY, repository, name, Map.of("description", "An order."));
  }

  TestOrgGraphBuilder operation(String repository, String name) {
    return fact(NodeKind.OPERATION, repository, name, Map.of("entity", "Order"));
  }

  TestOrgGraphBuilder serving(String repository, String operation) {
    return fact(
        NodeKind.OPERATION, repository, operation, Map.of("verb", "GET", "path", "/orders"));
  }

  TestOrgGraphBuilder requesting(String repository, String name, String request) {
    return fact(NodeKind.MESSAGE, repository, name, Map.of("request", request));
  }

  TestOrgGraphBuilder publishing(String repository, String name, String queue) {
    return fact(NodeKind.MESSAGE, repository, name, Map.of("publishes", queue));
  }

  TestOrgGraphBuilder fact(String repository, NodeKind kind, String name) {
    return fact(kind, repository, name, Map.of());
  }

  private TestOrgGraphBuilder fact(
      NodeKind kind, String repository, String name, Map<String, String> fields) {
    put(
        new Node(
            id(kind, name),
            kind,
            "code",
            new Span(repository + "/src/" + name + ".src", 3, 9),
            new TreeMap<>(fields)));
    return this;
  }

  TestOrgGraphBuilder requirement(String file, int first, int last) {
    put(
        new Node(
            id(NodeKind.REQUIREMENT, file + ":" + first),
            NodeKind.REQUIREMENT,
            "spec",
            new Span(file, first, last)));
    return this;
  }

  TestOrgGraphBuilder scenario(String file, int first, int last) {
    put(
        new Node(
            id(NodeKind.SCENARIO, file + ":" + first),
            NodeKind.SCENARIO,
            "spec",
            new Span(file, first, last)));
    return this;
  }

  TestOrgGraphBuilder document(String path) {
    put(new Node(new CanonicalId(path), NodeKind.DOCUMENT, "spec", new Span(path, 1, 1)));
    return this;
  }

  TestOrgGraphBuilder shop() {
    return container("shop-api", "Api", "Checkout")
        .entity("shop-api", "Order")
        .operation("shop-api", "Place");
  }

  TestOrgGraphBuilder webCallingApi() {
    return container("shop-api", "Api", "Checkout")
        .container("shop-web", "Web", "Checkout")
        .serving("shop-api", "GET /orders")
        .requesting("shop-web", "cart", "GET /orders");
  }

  TestOrgGraphBuilder text(String file, String text) {
    texts.put(file, text);
    return this;
  }

  FakeSpecTree tree(NodeKind kind) {
    return tree(kind, texts);
  }

  FakeSpecTree tree(NodeKind kind, Map<String, String> held) {
    return new FakeSpecTree(build(), Set.of(), Set.of(kind), Map.of(), Map.copyOf(held));
  }

  Map<String, String> committed() {
    Map<String, String> pages = new HashMap<>();
    for (Page page : new OrgPages(LIMITS, new PlainSpecFormat()).generate(build()).pages()) {
      pages.put("organization/" + page.path(), page.text());
    }
    return pages;
  }

  Graph build() {
    return new Graph(new ArrayList<>(nodes.values()), edges, List.of());
  }

  private void put(Node node) {
    nodes.put(node.id().value(), node);
  }

  private static CanonicalId id(NodeKind kind, String name) {
    return CanonicalId.namespaced("", kind.label(), name);
  }

  private static Edge edge(CanonicalId from, EdgeKind kind, CanonicalId to, Span span) {
    return new Edge(from, kind, to, span, to.value(), "");
  }
}
