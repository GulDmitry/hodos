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
import java.util.SortedMap;
import java.util.TreeMap;

public final class TestOrgGraphBuilder {

  private static final Span MODEL = new Span("model/workspace.json", 1, 1);

  private final TestOrgIdsBuilder ids = new TestOrgIdsBuilder();
  private final Map<String, Node> nodes = new LinkedHashMap<>();
  private final List<Edge> edges = new ArrayList<>();

  public TestOrgGraphBuilder container(String repository, String name, String... contexts) {
    CanonicalId container = ids.id(NodeKind.CONTAINER, "Shop/" + name);
    CanonicalId owner = ids.id(NodeKind.REPOSITORY, repository);
    nodes.put(container.value(), new Node(container, NodeKind.CONTAINER, "architecture", MODEL));
    nodes.put(
        owner.value(),
        new Node(owner, NodeKind.REPOSITORY, "architecture", new Span(repository, 1, 1)));
    edges.add(ids.edge(owner, EdgeKind.OWNS, container));
    for (String context : contexts) {
      CanonicalId part = ids.id(NodeKind.CONTEXT, context);
      nodes.put(part.value(), new Node(part, NodeKind.CONTEXT, "architecture", MODEL));
      edges.add(ids.edge(container, EdgeKind.PART_OF, part));
    }
    return this;
  }

  TestOrgGraphBuilder system(String name, String... containers) {
    CanonicalId system = ids.id(NodeKind.SYSTEM, name);
    nodes.put(system.value(), new Node(system, NodeKind.SYSTEM, "architecture", MODEL));
    for (String container : containers) {
      CanonicalId contained = ids.id(NodeKind.CONTAINER, name + "/" + container);
      nodes.put(
          contained.value(),
          new Node(
              contained,
              NodeKind.CONTAINER,
              "architecture",
              MODEL,
              new TreeMap<>(Map.of("technology", "Spring Boot"))));
      edges.add(ids.edge(contained, EdgeKind.PART_OF, system));
    }
    return this;
  }

  TestOrgGraphBuilder described(String container, String description) {
    Node held = Objects.requireNonNull(nodes.get("#container:" + container));
    SortedMap<String, String> fields = new TreeMap<>(held.fields());
    fields.put("description", description);
    nodes.put(
        held.id().value(), new Node(held.id(), held.kind(), held.layer(), held.span(), fields));
    return this;
  }

  public TestOrgGraphBuilder entity(String repository, String name, String description) {
    return fact(NodeKind.ENTITY, repository, name, Map.of("description", description));
  }

  public TestOrgGraphBuilder operation(String repository, String name, String entity) {
    return fact(NodeKind.OPERATION, repository, name, Map.of("entity", entity));
  }

  public TestOrgGraphBuilder requesting(String repository, String name, String request) {
    return fact(NodeKind.MESSAGE, repository, name, Map.of("request", request));
  }

  TestOrgGraphBuilder linked(String from, EdgeKind kind, String to, String text) {
    edges.add(new Edge(new CanonicalId(from), kind, new CanonicalId(to), MODEL, text, text));
    return this;
  }

  public TestOrgGraphBuilder fact(String repository, NodeKind kind, String name) {
    return fact(kind, repository, name, Map.of());
  }

  public TestOrgGraphBuilder fact(
      NodeKind kind, String repository, String name, Map<String, String> fields) {
    CanonicalId id = ids.id(kind, name);
    nodes.put(
        id.value(),
        new Node(
            id,
            kind,
            "code",
            new Span(repository + "/src/" + name + ".src", 3, 9),
            new TreeMap<>(fields)));
    return this;
  }

  public TestOrgGraphBuilder with(Node node) {
    nodes.put(node.id().value(), node);
    return this;
  }

  public TestOrgGraphBuilder with(Edge edge) {
    edges.add(edge);
    return this;
  }

  public TestOrgGraphBuilder publishing(String repository, String name, String queue) {
    return fact(NodeKind.MESSAGE, repository, name, Map.of("publishes", queue));
  }

  public TestOrgGraphBuilder serving(String repository, String name, Map<String, String> fields) {
    return fact(NodeKind.OPERATION, repository, name, fields);
  }

  public Graph build() {
    return new Graph(new ArrayList<>(nodes.values()), edges, List.of());
  }
}
