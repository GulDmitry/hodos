package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import java.util.List;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class RouteCollectorTest {

  @Test
  void whenACapabilityGovernsAGlobInAnotherSegmentThenItIsARouteOfTheCapability() {
    RouteCollector routes = new RouteCollector();

    routes.see(
        new Segment(
            "a.md",
            List.of(TestRouteNodesBuilder.node("pay#capability:pay", NodeKind.CAPABILITY)),
            List.of(),
            new TreeMap<>(),
            new TreeMap<>(),
            List.of()));
    routes.see(
        new Segment(
            "b.md",
            List.of(),
            List.of(
                TestRouteNodesBuilder.governs(
                    "pay#capability:pay", "#glob:src/pay/**", EdgeKind.GOVERNS)),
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
                TestRouteNodesBuilder.node("pay#capability:pay", NodeKind.CAPABILITY),
                TestRouteNodesBuilder.node("pay#requirement:charge", NodeKind.REQUIREMENT)),
            List.of(
                TestRouteNodesBuilder.governs(
                    "pay#capability:pay", "#glob:src/a/**", EdgeKind.MENTIONS),
                TestRouteNodesBuilder.governs(
                    "pay#requirement:charge", "#glob:src/b/**", EdgeKind.GOVERNS)),
            new TreeMap<>(),
            new TreeMap<>(),
            List.of()));

    assertThat(routes.routes()).isEmpty();
  }
}
