package dev.hodos.adapter.treesitter;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.sql.SqlLayer;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.layer.FieldFact;
import dev.hodos.core.layer.MountedLayer;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class JpaFactsTest {

  @Test
  void entityFieldCarriesItsColumnAndType() {
    JpaFacts facts =
        new JpaFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "Order.java",
                    """
                    @Entity
                    class Order {
                      @Column(name = "order_no", nullable = false)
                      private String number;
                      private int qty;
                      static final String SKIP = "x";
                    }
                    """)));

    assertThat(facts.facts().nodes())
        .extracting(node -> node.id().value())
        .containsExactly("#entity:jpa:Order", "#field:jpa:order.order_no", "#field:jpa:order.qty");
    assertThat(facts.facts().nodes())
        .allSatisfy(node -> assertThat(node.fields()).doesNotContainKey("display"));
    assertThat(facts.facts().nodes().get(1).fields())
        .containsEntry("nullable", "false")
        .containsEntry("type", "text");
    assertThat(facts.facts().nodes().get(2).fields())
        .containsEntry("nullable", "true")
        .containsEntry("type", "integer");
  }

  @Test
  void twoClassesOfOneSimpleNameInTwoPackagesAreTwoEntitiesWithTwoFields() {
    JpaFacts facts =
        new JpaFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "a/Order.java",
                    "package a.b;\n@Entity\nclass Order {\n  private int qty;\n}\n",
                    "c/Order.java",
                    "package c.d;\n@Entity\nclass Order {\n  private int qty;\n}\n")));

    assertThat(facts.facts().nodes())
        .extracting(node -> node.id().value())
        .containsExactlyInAnyOrder(
            "#entity:jpa:a.b.Order",
            "#entity:jpa:c.d.Order",
            "#field:jpa:a.b.order.qty",
            "#field:jpa:c.d.order.qty");
    assertThat(facts.facts().nodes())
        .filteredOn(node -> node.id().value().startsWith("#entity"))
        .allSatisfy(node -> assertThat(node.fields()).containsEntry("display", "jpa:Order"));
    assertThat(facts.facts().nodes())
        .filteredOn(node -> node.id().value().startsWith("#field"))
        .allSatisfy(node -> assertThat(node.fields()).containsEntry("display", "jpa:order.qty"));
  }

  @Test
  void simpleNameInSpecResolvesOnlyWhileOneClassCarriesIt() {
    JpaFacts one =
        new JpaFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of("a/Order.java", "package a.b;\n@Entity\nclass Order {\n  int qty;\n}\n")));
    JpaFacts two =
        new JpaFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "a/Order.java",
                    "package a.b;\n@Entity\nclass Order {\n  int qty;\n}\n",
                    "c/Order.java",
                    "package c.d;\n@Entity\nclass Order {\n  int qty;\n}\n")));

    assertThat(one.named("Order.qty")).map(CanonicalId::value).contains("#field:jpa:a.b.order.qty");
    assertThat(two.named("Order.qty")).isEmpty();
    assertThat(two.named("a.b.Order.qty"))
        .map(CanonicalId::value)
        .contains("#field:jpa:a.b.order.qty");
  }

  @Test
  void nestedClassFieldOfTheSameNameIsItsOwnFieldNode() {
    JpaFacts facts =
        new JpaFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "Order.java",
                    """
                    @Entity
                    class Order {
                      private int qty;
                      static class Line {
                        private int qty;
                      }
                    }
                    """)));

    assertThat(facts.facts().nodes())
        .extracting(node -> node.id().value())
        .containsExactlyInAnyOrder(
            "#entity:jpa:Order", "#field:jpa:order.qty", "#field:jpa:order.line.qty");
  }

  @Test
  void entityAnnotationWithNameIsOneEntity() {
    JpaFacts facts =
        new JpaFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "Order.java",
                    """
                    @Entity(name = "purchase")
                    class Order {
                      private int qty;
                    }
                    """)));

    assertThat(facts.facts().nodes())
        .extracting(node -> node.id().value())
        .containsExactly("#entity:jpa:Order", "#field:jpa:order.qty");
  }

  @Test
  void sqlAndJpaReadingOneMountHoldingOrdersTotalGiveTwoFieldIds() {
    SqlLayer sql =
        new SqlLayer(
            new TreeMap<>(Map.of("shop/db/V1.sql", "CREATE TABLE orders (total INT NOT NULL);\n")));
    JpaFacts jpa =
        new JpaFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "shop/src/Orders.java",
                    """
                    @Entity
                    @Table(name = "orders")
                    class Orders {
                      private int total;
                    }
                    """)));

    List<String> ids =
        List.of(sql.facts().nodes(), new MountedLayer("shop", jpa).facts().nodes()).stream()
            .flatMap(List::stream)
            .filter(node -> node.id().value().startsWith("#field:"))
            .map(Node::id)
            .map(CanonicalId::value)
            .toList();

    assertThat(ids)
        .containsExactlyInAnyOrder("#field:schema:orders.total", "#field:jpa:shop/orders.total");
  }

  @Test
  void entityFileDeclaresEntityAndFieldKindsAndPlainClassDeclaresNone() {
    assertThat(
            new JpaFacts(
                    new TreeSitterQueries(),
                    new TreeMap<>(
                        Map.of("Order.java", "@Entity\nclass Order { private int qty; }\n")))
                .kinds())
        .containsExactlyInAnyOrder(NodeKind.ENTITY, NodeKind.FIELD);
    assertThat(
            new JpaFacts(new TreeSitterQueries(), new TreeMap<>(Map.of("A.java", "class A {}\n")))
                .kinds())
        .isEmpty();
  }

  @Test
  void fieldOfClassTwoLevelsDeepIsNamedByTheOuterToTheInnerClassInOrder() {
    JpaFacts facts =
        new JpaFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "Order.java",
                    """
                    @Entity
                    class Order {
                      static class Line {
                        static class Part {
                          private int qty;
                        }
                      }
                    }
                    """)));

    assertThat(facts.facts().nodes())
        .extracting(node -> node.id().value())
        .containsExactlyInAnyOrder("#entity:jpa:Order", "#field:jpa:order.line.part.qty");
  }

  @Test
  void entityNestedInPlainClassNamesItsFieldsWithoutTheEnclosingClass() {
    JpaFacts facts =
        new JpaFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "Outer.java",
                    """
                    class Outer {
                      @Entity
                      static class Order {
                        private int qty;
                      }
                    }
                    """)));

    assertThat(facts.facts().nodes())
        .extracting(node -> node.id().value())
        .containsExactlyInAnyOrder("#entity:jpa:Order", "#field:jpa:order.qty");
  }

  @Nested
  class Enums {

    @Test
    void enumIsValueSetOfItsConstants() {
      JpaFacts facts =
          new JpaFacts(
              new TreeSitterQueries(),
              new TreeMap<>(Map.of("Status.java", "enum Status { OPEN, CLOSED }\n")));

      assertThat(facts.facts().nodes())
          .singleElement()
          .satisfies(
              node -> assertThat(FieldFact.valuesOf(node)).containsExactly("OPEN", "CLOSED"));
    }

    @Test
    void fileHoldingThirtyEnumsIsQueriedConstantNumberOfTimes() {
      FakeCountingQueries counting = new FakeCountingQueries();
      String source =
          IntStream.range(0, 30)
              .mapToObj(index -> "enum Kind" + index + " { A, B }\n")
              .collect(Collectors.joining());

      JpaFacts facts = new JpaFacts(counting, new TreeMap<>(Map.of("Kinds.java", source)));

      assertThat(facts.facts().nodes()).hasSize(30);
      assertThat(counting.queries()).hasSizeLessThanOrEqualTo(8);
    }

    @Test
    void enumOfFileWithTwoEnumsCarriesTheSpanOfItsOwnDeclaration() {
      JpaFacts facts =
          new JpaFacts(
              new TreeSitterQueries(),
              new TreeMap<>(
                  Map.of("Status.java", "enum Kind { A }\nenum Status { OPEN, CLOSED }\n")));

      assertThat(facts.facts().nodes())
          .filteredOn(node -> node.id().value().contains("status"))
          .singleElement()
          .satisfies(node -> assertThat(node.span().firstLine()).isEqualTo(2));
    }
  }
}
