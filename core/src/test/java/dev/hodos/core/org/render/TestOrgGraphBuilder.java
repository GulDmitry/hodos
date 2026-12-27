package dev.hodos.core.org.render;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

final class TestOrgGraphBuilder {

  private final Map<String, Node> nodes = new LinkedHashMap<>();
  private final List<Edge> edges = new ArrayList<>();

  TestOrgGraphBuilder container(String repository, String name, String... contexts) {
    Span model = new Span("model/workspace.json", 1, 1);
    CanonicalId container = id(NodeKind.CONTAINER, "Shop/" + name);
    put(new Node(container, NodeKind.CONTAINER, "architecture", model));
    put(
        new Node(
            id(NodeKind.REPOSITORY, repository),
            NodeKind.REPOSITORY,
            "architecture",
            new Span(repository, 1, 1)));
    edges.add(edge(id(NodeKind.REPOSITORY, repository), EdgeKind.OWNS, container));
    for (String context : contexts) {
      put(new Node(id(NodeKind.CONTEXT, context), NodeKind.CONTEXT, "architecture", model));
      edges.add(edge(container, EdgeKind.PART_OF, id(NodeKind.CONTEXT, context)));
    }
    return this;
  }

  Graph shop(String description) {
    return container("shop-api", "Api", "Checkout")
        .entity("shop-api", "Order", description)
        .operation("shop-api", "Place", "Order")
        .build();
  }

  Graph contexts(String... contexts) {
    for (String context : contexts) {
      container("repo-" + context, "Api" + context, context)
          .entity("repo-" + context, "E" + context, "d");
    }
    return build();
  }

  TestOrgGraphBuilder system(String name, String... containers) {
    Span model = new Span("model/workspace.json", 1, 1);
    CanonicalId system = id(NodeKind.SYSTEM, name);
    put(new Node(system, NodeKind.SYSTEM, "architecture", model));
    for (String container : containers) {
      CanonicalId contained = id(NodeKind.CONTAINER, name + "/" + container);
      put(
          new Node(
              contained,
              NodeKind.CONTAINER,
              "architecture",
              model,
              new TreeMap<>(Map.of("technology", "Spring Boot"))));
      edges.add(edge(contained, EdgeKind.PART_OF, system));
    }
    return this;
  }

  TestOrgGraphBuilder described(String container, String description) {
    Node held = Objects.requireNonNull(nodes.get("#container:" + container));
    TreeMap<String, String> fields = new TreeMap<>(held.fields());
    fields.put("description", description);
    put(new Node(held.id(), held.kind(), held.layer(), held.span(), fields));
    return this;
  }

  TestOrgGraphBuilder entity(String repository, String name, String description) {
    return fact(NodeKind.ENTITY, repository, name, Map.of("description", description));
  }

  TestOrgGraphBuilder operation(String repository, String name, String entity) {
    return fact(NodeKind.OPERATION, repository, name, Map.of("entity", entity));
  }

  TestOrgGraphBuilder requesting(String repository, String name, String request) {
    return fact(NodeKind.MESSAGE, repository, name, Map.of("request", request));
  }

  TestOrgGraphBuilder linked(String from, EdgeKind kind, String to, String text) {
    edges.add(
        new Edge(
            new CanonicalId(from),
            kind,
            new CanonicalId(to),
            new Span("model/workspace.json", 1, 1),
            text,
            text));
    return this;
  }

  TestOrgGraphBuilder publishing(String repository, String name, String queue) {
    return fact(NodeKind.MESSAGE, repository, name, Map.of("publishes", queue));
  }

  TestOrgGraphBuilder listening(String repository, String name, String queue) {
    return fact(NodeKind.MESSAGE, repository, name, Map.of("listens", queue));
  }

  TestOrgGraphBuilder serving(String repository, String name, Map<String, String> fields) {
    return fact(NodeKind.OPERATION, repository, name, fields);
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
            new Span(repository + "/src/" + name + ".java", 3, 9),
            new TreeMap<>(fields)));
    return this;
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

  private static Edge edge(CanonicalId from, EdgeKind kind, CanonicalId to) {
    return new Edge(from, kind, to, new Span("model/workspace.json", 1, 1), to.value(), "");
  }
}
