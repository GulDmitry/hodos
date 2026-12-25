package dev.hodos.adapter.java;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class EntityLayerTest {

  @Test
  void entityFieldsGiveTheirColumnTypeFamilyNullabilityAndLine() {
    EntityLayer layer =
        new EntityLayer(
            new TreeMap<>(
                Map.of(
                    "src/Order.java",
                    """
                    package shop;

                    @Entity
                    @Table(name = "orders")
                    class Order {
                      @Id private Long id;
                      @Column(name = "memo") private String note;
                      @Column(nullable = false) private BigDecimal total;
                      private int lines;
                      private byte[] scan;
                      @Transient private String shown;
                      @ManyToOne private Customer buyer;
                      private static final String KIND = "order";
                      private List<String> tags;
                    }
                    """,
                    "src/Plain.java",
                    "@Embeddable class Plain { private String name; }")));

    assertThat(layer.facts().nodes())
        .extracting(Node::id, Node::span, Node::fields)
        .containsExactly(
            tuple(
                new CanonicalId("#field:entity:orders.id"),
                new Span("src/Order.java", 6, 6),
                Map.of("type", "integer", "nullable", "false")),
            tuple(
                new CanonicalId("#field:entity:orders.lines"),
                new Span("src/Order.java", 9, 9),
                Map.of("type", "integer", "nullable", "false")),
            tuple(
                new CanonicalId("#field:entity:orders.memo"),
                new Span("src/Order.java", 7, 7),
                Map.of("type", "text", "nullable", "true")),
            tuple(
                new CanonicalId("#field:entity:orders.scan"),
                new Span("src/Order.java", 10, 10),
                Map.of("type", "binary", "nullable", "true")),
            tuple(
                new CanonicalId("#field:entity:orders.tags"),
                new Span("src/Order.java", 14, 14),
                Map.of("nullable", "true")),
            tuple(
                new CanonicalId("#field:entity:orders.total"),
                new Span("src/Order.java", 8, 8),
                Map.of("type", "decimal", "nullable", "false")));
    assertThat(layer.named("orders.memo")).contains(new CanonicalId("#field:entity:orders.memo"));
    assertThat(layer.named("plain.name")).isEmpty();
  }

  @Test
  void entityWithoutTableIsNamedByItsEntityNameOrElseItsClass() {
    EntityLayer layer =
        new EntityLayer(
            new TreeMap<>(
                Map.of(
                    "src/Refund.java",
                    "@Entity(name = \"Refunds\") class Refund { String reason; }",
                    "src/Line.java",
                    "@jakarta.persistence.Entity class Line { String sku; }")));

    assertThat(layer.facts().nodes())
        .extracting(Node::id)
        .containsExactly(
            new CanonicalId("#field:entity:line.sku"),
            new CanonicalId("#field:entity:refunds.reason"));
  }

  @Test
  void everyUnquotedEntityAndFieldNameMapsToSnakeCaseAnnotatedOrNot() {
    EntityLayer layer =
        new EntityLayer(
            new TreeMap<>(
                Map.of(
                    "src/OrderLine.java",
                    """
                    @Entity
                    class OrderLine {
                      private String unitPrice;
                      @Column(name = "skuCode") private String sku;
                      private String sizeX;
                      private String URLValue;
                      private String pdfURL;
                      private String line2Total;
                      @Schema(name = "Weight") @Column(name = "weightGrams") private int weight;
                    }
                    """,
                    "src/Refund.java",
                    """
                    @Entity
                    @Table(name = "RefundEntry")
                    class Refund {
                      @Column(name = "\\"reasonCode\\"") private String reason;
                    }
                    """)));

    assertThat(layer.facts().nodes())
        .extracting(Node::id)
        .containsExactly(
            new CanonicalId("#field:entity:order_line.line2_total"),
            new CanonicalId("#field:entity:order_line.pdfurl"),
            new CanonicalId("#field:entity:order_line.sizex"),
            new CanonicalId("#field:entity:order_line.sku_code"),
            new CanonicalId("#field:entity:order_line.unit_price"),
            new CanonicalId("#field:entity:order_line.urlvalue"),
            new CanonicalId("#field:entity:order_line.weight_grams"),
            new CanonicalId("#field:entity:refund_entry.reasoncode"));
  }

  @Test
  void enumFieldHoldsItsConstantsAndIsTextWhenStoredByName() {
    EntityLayer layer =
        new EntityLayer(
            new TreeMap<>(
                Map.of(
                    "src/Order.java",
                    """
                    @Entity
                    @Table(name = "orders")
                    class Order {
                      @Enumerated(EnumType.STRING) private Status status;
                      private Status previous;
                      @Enumerated(EnumType.ORDINAL) private Status ranked;
                    }
                    """,
                    "src/Status.java",
                    "enum Status { OPEN, PAID; String label() { return name(); } }")));

    assertThat(layer.facts().nodes())
        .extracting(Node::id, Node::fields)
        .containsExactly(
            tuple(
                new CanonicalId("#field:entity:orders.previous"),
                Map.of("type", "integer", "nullable", "true", "values", "OPEN\nPAID")),
            tuple(
                new CanonicalId("#field:entity:orders.ranked"),
                Map.of("type", "integer", "nullable", "true", "values", "OPEN\nPAID")),
            tuple(
                new CanonicalId("#field:entity:orders.status"),
                Map.of("type", "text", "nullable", "true", "values", "OPEN\nPAID")));
  }

  @Test
  void sourceThatDoesNotParseGivesParseDiagnosticNamingTheFileTheLineAndTheProblem() {
    EntityLayer layer =
        new EntityLayer(new TreeMap<>(Map.of("src/Order.java", "@Entity\nclass Order {\n  int")));

    assertThat(layer.facts().diagnostics())
        .extracting(
            Diagnostic::code,
            diagnostic -> diagnostic.subject().startsWith("Parse error. Found <EOF>, expected"),
            Diagnostic::spans)
        .containsExactly(tuple("parse-error", true, List.of(new Span("src/Order.java", 3, 3))));
  }

  @Test
  void entitySourceGivesTheFieldKind() {
    assertThat(
            new EntityLayer(
                    new TreeMap<>(
                        Map.of("src/Order.java", "@Entity class Order { private int id; }")))
                .kinds())
        .containsExactly(NodeKind.FIELD);
  }

  @Test
  void noEntitySourceGivesNoKind() {
    assertThat(new EntityLayer(new TreeMap<>()).kinds()).isEmpty();
  }
}
