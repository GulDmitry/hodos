package dev.hodos.adapter.graphql;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.layer.FieldFact;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class SdlLayerTest {

  @Test
  void queryFieldIsAnOperationNamedByItsTypeAndField() {
    SdlLayer layer =
        new SdlLayer(
            new TreeMap<>(
                Map.of(
                    "api/shop.graphql",
                    """
                    type Query {
                      orders: [Order!]!

                      "One order"
                      order(id: ID!): Order
                    }

                    type Mutation {
                      cancelOrder(id: ID!): Order
                    }

                    type Order {
                      id: ID!
                    }
                    """)));

    assertThat(layer.facts().nodes())
        .filteredOn(node -> node.kind() == NodeKind.OPERATION)
        .extracting(Node::id, Node::span)
        .containsExactly(
            org.assertj.core.groups.Tuple.tuple(
                new CanonicalId("#operation:Mutation.cancelOrder"),
                new Span("api/shop.graphql", 9, 9)),
            org.assertj.core.groups.Tuple.tuple(
                new CanonicalId("#operation:Query.order"), new Span("api/shop.graphql", 4, 5)),
            org.assertj.core.groups.Tuple.tuple(
                new CanonicalId("#operation:Query.orders"), new Span("api/shop.graphql", 2, 2)));
    assertThat(layer.named("Query.order")).contains(new CanonicalId("#operation:Query.order"));
    assertThat(layer.named("Query.missing")).isEmpty();
    assertThat(layer.kinds())
        .containsExactlyInAnyOrder(NodeKind.OPERATION, NodeKind.ENTITY, NodeKind.FIELD);
  }

  @Test
  void enumOfTheSchemaIsValueSetTheEnumsGateCompares() {
    SdlLayer layer =
        new SdlLayer(
            new TreeMap<>(
                Map.of(
                    "api/shop.graphql",
                    """
                    enum Status { OPEN PAID }

                    type Order {
                      status: Status!
                      note: String
                    }
                    """)));

    Node status =
        layer.facts().nodes().stream()
            .filter(node -> "#field:graphql:order.status".equals(node.id().value()))
            .findFirst()
            .orElseThrow();

    assertThat(FieldFact.valuesOf(status)).containsExactly("OPEN", "PAID");
    assertThat(status.fields()).containsEntry("nullable", "false");
    assertThat(layer.named("Order.status")).contains(status.id());
    assertThat(layer.facts().nodes())
        .filteredOn(node -> node.kind() == NodeKind.ENTITY)
        .extracting(Node::id)
        .containsExactly(new CanonicalId("#entity:Order"));
  }

  @Test
  void schemaSplitAcrossFilesIsReadAsOne() {
    SdlLayer layer =
        new SdlLayer(
            new TreeMap<>(
                Map.of(
                    "api/a.graphql",
                    """
                    type Query {
                      orders: [Order!]!
                    }

                    type Order {
                      status: Status
                    }
                    """,
                    "api/b.graphql",
                    """
                    extend type Query {
                      refunds: [Order!]!
                    }

                    enum Status { OPEN }

                    extend enum Status { PAID }
                    """)));

    assertThat(layer.facts().nodes())
        .filteredOn(node -> node.kind() == NodeKind.OPERATION)
        .extracting(node -> node.id().value())
        .containsExactly("#operation:Query.orders", "#operation:Query.refunds");
    assertThat(
            layer.facts().nodes().stream()
                .filter(node -> "#field:graphql:order.status".equals(node.id().value()))
                .map(FieldFact::valuesOf))
        .containsExactly(java.util.List.of("OPEN", "PAID"));
    assertThat(layer.facts().diagnostics()).isEmpty();
  }

  @Test
  void schemaThatDoesNotParseIsParseError() {
    SdlLayer layer =
        new SdlLayer(new TreeMap<>(Map.of("api/bad.graphql", "type Query {\n  orders: \n")));

    assertThat(layer.facts().diagnostics())
        .extracting(Diagnostic::code)
        .containsExactly("parse-error");
    assertThat(layer.facts().diagnostics().getFirst().spans().getFirst().file())
        .isEqualTo("api/bad.graphql");
    assertThat(layer.facts().diagnostics().getFirst().spans().getFirst().firstLine()).isEqualTo(3);
    assertThat(layer.named("Query.orders")).isEqualTo(Optional.empty());
  }

  @Test
  void typesNamedInTheSchemaDefinitionAreTheRootsAndQueryIsThenAnEntity() {
    SdlLayer layer =
        new SdlLayer(
            new TreeMap<>(
                Map.of(
                    "api/shop.graphql",
                    """
                    schema { query: Root mutation: Writes }

                    type Root { orders: Int }

                    type Writes { cancel: Int }

                    type Query { note: String }
                    """)));

    assertThat(layer.facts().nodes())
        .extracting(node -> node.id().value())
        .containsExactlyInAnyOrder(
            "#operation:Root.orders",
            "#operation:Writes.cancel",
            "#entity:Query",
            "#field:graphql:query.note");
  }

  @Test
  void inputObjectIsEntityWithItsFieldsAndTheLastTypeOfFileEndsOnItsLastField() {
    SdlLayer layer =
        new SdlLayer(
            new TreeMap<>(
                Map.of(
                    "api/shop.graphql",
                    "input OrderFilter {\n  status: String!\n  tags: [String!]\n  limit: Int\n}")));

    assertThat(layer.facts().nodes())
        .filteredOn(node -> node.kind() == NodeKind.ENTITY)
        .extracting(Node::id, Node::span)
        .containsExactly(
            org.assertj.core.groups.Tuple.tuple(
                new CanonicalId("#entity:OrderFilter"), new Span("api/shop.graphql", 1, 4)));
    assertThat(layer.facts().nodes())
        .filteredOn(node -> node.kind() == NodeKind.FIELD)
        .extracting(node -> node.id().value(), Node::span, node -> node.fields().get("type"))
        .containsExactlyInAnyOrder(
            org.assertj.core.groups.Tuple.tuple(
                "#field:graphql:orderfilter.status", new Span("api/shop.graphql", 2, 2), "text"),
            org.assertj.core.groups.Tuple.tuple(
                "#field:graphql:orderfilter.tags", new Span("api/shop.graphql", 3, 3), null),
            org.assertj.core.groups.Tuple.tuple(
                "#field:graphql:orderfilter.limit", new Span("api/shop.graphql", 4, 4), "integer"));
  }
}
