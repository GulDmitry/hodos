package dev.hodos.core.org.render;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.org.Calls;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SurfacesTest {

  @Test
  void operationWithOneVerbAndOnePathIsServedUnderThemAndOneWithOnlyOneVerbUnderItsName() {
    Graph graph =
        new TestOrgGraphBuilder()
            .container("shop-api", "Api", "Checkout")
            .fact(
                NodeKind.OPERATION,
                "shop-api",
                "Find",
                Map.of("verb", "GET", "path", "/orders/{id}"))
            .fact(NodeKind.OPERATION, "shop-api", "Place", Map.of("verb", "POST"))
            .fact(NodeKind.OPERATION, "shop-api", "Cancel", Map.of("path", "/cancel"))
            .build();

    List<Calls.Surface> surfaces = Surfaces.of(graph, new Homes(graph));

    assertThat(surfaces)
        .singleElement()
        .satisfies(surface ->
            assertThat(surface.serves()).containsExactly("Cancel", "GET /orders/{id}", "Place"));
  }

  @Test
  void factPublishingOneQueueAndFactListeningToOneAreTwoSurfacesOfTheirRepositories() {
    Graph graph =
        new TestOrgGraphBuilder()
            .container("shop-api", "Api", "Checkout")
            .container("shop-web", "Web", "Checkout")
            .fact(NodeKind.MESSAGE, "shop-api", "Placed", Map.of("publishes", "orders.placed"))
            .fact(NodeKind.MESSAGE, "shop-web", "OnPlaced", Map.of("listens", "orders.placed"))
            .build();

    List<Calls.Surface> surfaces = Surfaces.of(graph, new Homes(graph));

    assertThat(surfaces)
        .extracting(
            surface -> surface.repository().value(),
            surface -> surface.publishes().stream().map(Calls.Call::text).toList(),
            Calls.Surface::listens)
        .containsExactlyInAnyOrder(
            tuple("#repository:shop-api", List.of("orders.placed"), Set.of()),
            tuple("#repository:shop-web", List.of(), Set.of("orders.placed")));
  }

  @Test
  void operationMarkedUnresolvedIsServedByNoRepository() {
    Graph graph =
        new TestOrgGraphBuilder()
            .container("shop-api", "Api", "Checkout")
            .fact(NodeKind.OPERATION, "shop-api", "Find", Map.of("unresolved", "true"))
            .build();

    assertThat(Surfaces.of(graph, new Homes(graph))).isEmpty();
  }
}
