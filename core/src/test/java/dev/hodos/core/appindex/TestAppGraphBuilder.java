package dev.hodos.core.appindex;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

final class TestAppGraphBuilder {

  private static final String FILE = "openspec/specs/shop/spec.md";

  private final List<Node> nodes = new ArrayList<>();
  private final List<Edge> edges = new ArrayList<>();
  private CanonicalId requirement = new CanonicalId("");

  TestAppGraphBuilder requirement(String title, int firstLine, int lastLine) {
    requirement =
        CanonicalId.namespaced(
            "shop", "requirement", title.toLowerCase(Locale.ROOT).replace(' ', '-'));
    nodes.add(
        new Node(
            requirement,
            NodeKind.REQUIREMENT,
            "spec",
            new Span(FILE, firstLine, lastLine),
            new TreeMap<>(Map.of("title", title))));
    return this;
  }

  TestAppGraphBuilder scenario(String title, int line, String given, String when, String then) {
    nodes.add(
        new Node(
            new CanonicalId(requirement.value() + "/" + title),
            NodeKind.SCENARIO,
            "spec",
            new Span(FILE, line, line + 3),
            new TreeMap<>(Map.of("given", given, "when", when, "then", then))));
    return this;
  }

  TestAppGraphBuilder operation(String title) {
    nodes.add(
        new Node(
            CanonicalId.namespaced("", "operation", title),
            NodeKind.OPERATION,
            "api",
            new Span("api/openapi.yaml", 1, 1)));
    return this;
  }

  TestAppGraphBuilder screen(String state, String route) {
    nodes.add(
        new Node(
            CanonicalId.namespaced("", "ui-state", state),
            NodeKind.UI_STATE,
            "ui",
            new Span("ui/routes.yaml", 1, 1),
            new TreeMap<>(Map.of("route", route, "key", state))));
    return this;
  }

  TestAppGraphBuilder state(String entity, String title) {
    nodes.add(
        new Node(
            CanonicalId.namespaced("states.md", "state", title),
            NodeKind.STATE,
            "spec",
            new Span("states.md", 1, 1),
            new TreeMap<>(Map.of("entity", entity, "title", title))));
    return this;
  }

  TestAppGraphBuilder names(int line, String target) {
    edges.add(
        new Edge(
            requirement,
            EdgeKind.SPECIFIES,
            new CanonicalId(target),
            new Span(FILE, line, line),
            target,
            target));
    return this;
  }

  TestAppGraphBuilder section(String title, int line) {
    requirement = CanonicalId.namespaced("shop", "section", title);
    nodes.add(
        new Node(
            requirement,
            NodeKind.SECTION,
            "spec",
            new Span(FILE, line, line + 3),
            new TreeMap<>(Map.of("title", title))));
    return this;
  }

  TestAppGraphBuilder edge(EdgeKind kind, int line, String target, boolean resolved) {
    edges.add(
        new Edge(
            requirement,
            kind,
            new CanonicalId(target),
            new Span(FILE, line, line),
            target,
            target,
            resolved,
            new TreeMap<>()));
    return this;
  }

  Graph build() {
    return new Graph(nodes, edges, List.of());
  }
}
