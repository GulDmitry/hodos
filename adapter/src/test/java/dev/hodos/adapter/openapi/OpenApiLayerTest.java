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
    assertThat(layer.kinds()).containsExactlyInAnyOrder(NodeKind.OPERATION, NodeKind.FIELD);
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
  void schemaPropertyIsFieldAtItsLineHoldingItsEnumValues() {
    OpenApiLayer layer =
        new OpenApiLayer(
            new TreeMap<>(
                Map.of(
                    "api/openapi.yaml",
                    """
                    openapi: 3.1.0
                    components:
                      schemas:
                        Order:
                          required: [status]
                          properties:
                            id:
                              type: integer
                            status:
                              type: string
                              enum: [open, paid]
                            channel:
                              type: string
                              enum: [shop, phone]
                    """)));

    assertThat(layer.facts().nodes())
        .containsExactly(
            new Node(
                new CanonicalId("#field:api:order.channel"),
                NodeKind.FIELD,
                "api",
                new Span("api/openapi.yaml", 12, 12),
                new TreeMap<>(Map.of("type", "text", "nullable", "true", "values", "shop\nphone"))),
            new Node(
                new CanonicalId("#field:api:order.id"),
                NodeKind.FIELD,
                "api",
                new Span("api/openapi.yaml", 7, 7),
                new TreeMap<>(Map.of("type", "integer", "nullable", "true"))),
            new Node(
                new CanonicalId("#field:api:order.status"),
                NodeKind.FIELD,
                "api",
                new Span("api/openapi.yaml", 9, 9),
                new TreeMap<>(
                    Map.of("type", "text", "nullable", "false", "values", "open\npaid"))));
    assertThat(layer.named("Order.status")).contains(new CanonicalId("#field:api:order.status"));
    assertThat(layer.named("Refund.status")).isEmpty();
  }

  @Test
  void propertyTypedAsNullFirstAndStringIsTextAndNullable() {
    OpenApiLayer layer =
        new OpenApiLayer(
            new TreeMap<>(
                Map.of(
                    "api/openapi.yaml",
                    """
                    openapi: 3.1.0
                    components:
                      schemas:
                        Order:
                          required: [note]
                          properties:
                            note:
                              type: ["null", string]
                    """)));

    assertThat(layer.facts().nodes())
        .singleElement()
        .satisfies(node ->
            assertThat(node.fields())
                .containsEntry("type", "text")
                .containsEntry("nullable", "true"));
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

  @Test
  void descriptionRepeatingOneKeyGivesParseDiagnosticNamingTheKeyAndNoOperation() {
    OpenApiLayer layer =
        new OpenApiLayer(
            new TreeMap<>(
                Map.of(
                    "api/openapi.yaml",
                    """
                    openapi: 3.1.0
                    paths:
                      /orders:
                        get:
                          responses: {}
                      /orders:
                        post:
                          responses: {}
                    """)));

    Graph facts = layer.facts();

    assertThat(facts.nodes()).isEmpty();
    assertThat(facts.diagnostics())
        .singleElement()
        .satisfies(diagnostic -> {
          assertThat(diagnostic.code()).isEqualTo("parse-error");
          assertThat(diagnostic.subject()).contains("Duplicate").contains("/orders");
        });
  }

  @Test
  void descriptionHoldingAnUnknownPropertyStillGivesItsOperation() {
    OpenApiLayer layer =
        new OpenApiLayer(
            new TreeMap<>(
                Map.of(
                    "api/openapi.yaml",
                    """
                    openapi: 3.1.0
                    x-owner: orders
                    paths:
                      /orders:
                        get:
                          x-audit: true
                          responses: {}
                    """)));

    assertThat(layer.facts().diagnostics()).isEmpty();
    assertThat(layer.facts().nodes())
        .extracting(Node::id)
        .containsExactly(new CanonicalId("#operation:GET /orders"));
  }
}
