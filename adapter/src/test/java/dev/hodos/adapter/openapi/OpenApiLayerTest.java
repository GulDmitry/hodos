package dev.hodos.adapter.openapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class OpenApiLayerTest {

  @Test
  void declaredOperationGivesOneOperationNodeWithItsSpanAndNoFinding() {
    OpenApiLayer layer =
        new OpenApiLayer(
            new TreeMap<>(
                Map.of(
                    "api/openapi.yaml",
                    """
                    openapi: 3.1.0
                    paths:
                      /orders:
                        post:
                          responses:
                            "201":
                              description: placed
                        get:
                          description: |
                            lists the orders,
                            newest first
                    """)));

    Graph facts = layer.facts();

    assertThat(facts.nodes())
        .containsExactly(
            new Node(
                new CanonicalId("#operation:GET /orders"),
                NodeKind.OPERATION,
                "api",
                new Span("api/openapi.yaml", 8, 11)),
            new Node(
                new CanonicalId("#operation:POST /orders"),
                NodeKind.OPERATION,
                "api",
                new Span("api/openapi.yaml", 4, 7)));
    assertThat(facts.diagnostics()).isEmpty();
    assertThat(layer.kinds()).containsExactly(NodeKind.OPERATION);
  }

  @Test
  void pathItemReferringInsideItsOwnDescriptionGivesItsOperationsAtTheReference() {
    OpenApiLayer layer =
        new OpenApiLayer(
            new TreeMap<>(
                Map.of(
                    "api/openapi.yaml",
                    """
                    openapi: 3.1.0
                    paths:
                      /orders:
                        $ref: "#/components/pathItems/orders"
                    components:
                      pathItems:
                        orders:
                          get: {}
                    """)));

    assertThat(layer.facts().nodes())
        .containsExactly(
            new Node(
                new CanonicalId("#operation:GET /orders"),
                NodeKind.OPERATION,
                "api",
                new Span("api/openapi.yaml", 4, 4)));
  }

  @Test
  void descriptionThatDoesNotParseGivesParseDiagnosticNamingTheFile() {
    OpenApiLayer layer =
        new OpenApiLayer(new TreeMap<>(Map.of("api/openapi.yaml", "openapi: [\n")));

    assertThat(layer.facts().diagnostics())
        .extracting(Diagnostic::code, Diagnostic::spans)
        .containsExactly(tuple("parse-error", List.of(new Span("api/openapi.yaml", 1, 1))));
  }

  @Test
  void methodAndPathNameAnOperationAndOtherWordsNone() {
    OpenApiLayer layer = new OpenApiLayer(new TreeMap<>());

    assertThat(layer.named("DELETE /orders/{id}"))
        .contains(new CanonicalId("#operation:DELETE /orders/{id}"));
    assertThat(layer.named("the orders")).isEmpty();
  }

  @Test
  void noDescriptionGivesNoKind() {
    assertThat(new OpenApiLayer(new TreeMap<>()).kinds()).isEmpty();
  }
}
