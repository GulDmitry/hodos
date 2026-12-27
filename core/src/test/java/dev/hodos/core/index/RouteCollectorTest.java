package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class RouteCollectorTest {

  private static IndexNode node(String id, NodeKind kind) {
    return new IndexNode(id, kind, new Span("a.md", 1, 2), "", 1, "", new TreeMap<>(Map.of()));
  }

  private static IndexEdge governs(String from, String to, EdgeKind kind) {
    return new IndexEdge(from, kind, to, new Span("a.md", 1, 2), "", true);
  }

  @Test
  void whenACapabilityGovernsAGlobInAnotherSegmentThenItIsARouteOfTheCapability() {
    RouteCollector routes = new RouteCollector();

    routes.see(
        new Segment(
            "a.md",
            List.of(node("pay#capability:pay", NodeKind.CAPABILITY)),
            List.of(),
            new TreeMap<>(),
            new TreeMap<>(),
            List.of()));
    routes.see(
        new Segment(
            "b.md",
            List.of(),
            List.of(governs("pay#capability:pay", "#glob:src/pay/**", EdgeKind.GOVERNS)),
            new TreeMap<>(),
            new TreeMap<>(),
            List.of()));

    assertThat(routes.routes()).containsExactly(new Route("src/pay/**", "pay#capability:pay"));
  }

  @Test
  void whenAnEdgeIsNoGovernsOfACapabilityThenItIsNoRoute() {
    RouteCollector routes = new RouteCollector();

    routes.see(
        new Segment(
            "a.md",
            List.of(
                node("pay#capability:pay", NodeKind.CAPABILITY),
                node("pay#requirement:charge", NodeKind.REQUIREMENT)),
            List.of(
                governs("pay#capability:pay", "#glob:src/a/**", EdgeKind.MENTIONS),
                governs("pay#requirement:charge", "#glob:src/b/**", EdgeKind.GOVERNS)),
            new TreeMap<>(),
            new TreeMap<>(),
            List.of()));

    assertThat(routes.routes()).isEmpty();
  }
}
