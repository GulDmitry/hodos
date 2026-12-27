package dev.hodos.core.layer;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class MountedLayerTest {

  private final CanonicalId held = CanonicalId.namespaced("", "operation", "spring:GET /health");
  private final CanonicalId unheld = CanonicalId.namespaced("", "operation", "spring:GET /other");

  private final MountedLayer layer =
      new MountedLayer(
          "shop",
          new FakeLayerSource(
              Set.of(NodeKind.OPERATION),
              new Graph(
                  List.of(
                      new Node(held, NodeKind.OPERATION, "spring", new Span("shop/A.java", 1, 1))),
                  List.of(),
                  List.of()),
              Map.of("GET /health", held, "GET /other", unheld)));

  @Test
  void factOfOneMountCarriesTheMountAfterItsLayer() {
    assertThat(layer.facts().nodes())
        .extracting(node -> node.id().value())
        .containsExactly("#operation:spring:shop/GET /health");
  }

  @Test
  void wordNamesTheFactWholeOrWithTheMountAsOnePrefix() {
    assertThat(layer.named("GET /health")).contains(layer.facts().nodes().getFirst().id());
    assertThat(layer.named("shop/GET /health")).contains(layer.facts().nodes().getFirst().id());
  }

  @Test
  void wordNoFactOfTheMountHoldsNamesTheIdWithoutOneMount() {
    assertThat(layer.named("GET /other")).contains(unheld);
  }

  @Test
  void pathStartingWithOneSlashJoinsTheMountWithExactlyOne() {
    CanonicalId screen = CanonicalId.namespaced("", "screen", "angular:/cart");
    MountedLayer web =
        new MountedLayer(
            "shop-web",
            new FakeLayerSource(
                Set.of(NodeKind.SCREEN),
                new Graph(
                    List.of(
                        new Node(
                            screen, NodeKind.SCREEN, "angular", new Span("shop-web/r.ts", 1, 1))),
                    List.of(),
                    List.of()),
                Map.of("/cart", screen)));

    assertThat(web.facts().nodes())
        .extracting(node -> node.id().value())
        .containsExactly("#screen:angular:shop-web/cart");
    assertThat(web.named("shop-web/cart")).contains(web.facts().nodes().getFirst().id());
  }
}
