package dev.hodos.adapter.treesitter;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.layer.FieldFact;
import dev.hodos.core.port.SourceQueries;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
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
  }

  @Test
  void simpleNameInASpecResolvesOnlyWhileOneClassCarriesIt() {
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

    assertThat(one.named("Order.qty")).map(id -> id.value()).contains("#field:jpa:a.b.order.qty");
    assertThat(two.named("Order.qty")).isEmpty();
    assertThat(two.named("a.b.Order.qty"))
        .map(id -> id.value())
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
  void enumIsAValueSetOfItsConstants() {
    JpaFacts facts =
        new JpaFacts(
            new TreeSitterQueries(),
            new TreeMap<>(Map.of("Status.java", "enum Status { OPEN, CLOSED }\n")));

    assertThat(facts.facts().nodes())
        .singleElement()
        .satisfies(node -> assertThat(FieldFact.valuesOf(node)).containsExactly("OPEN", "CLOSED"));
  }

  @Test
  void fileHoldingThirtyEnumsIsQueriedAConstantNumberOfTimes() {
    TreeSitterQueries real = new TreeSitterQueries();
    List<String> runs = new ArrayList<>();
    SourceQueries counting =
        (language, file, text) -> {
          SourceQueries.Parsed parsed = real.parse(language, file, text);
          return new SourceQueries.Parsed() {
            @Override
            public SourceQueries.Result run(String query) {
              runs.add(query);
              return parsed.run(query);
            }

            @Override
            public void close() {
              parsed.close();
            }
          };
        };
    StringBuilder source = new StringBuilder();
    for (int index = 0; index < 30; index++) {
      source.append("enum Kind").append(index).append(" { A, B }\n");
    }

    JpaFacts facts = new JpaFacts(counting, new TreeMap<>(Map.of("Kinds.java", source.toString())));

    assertThat(facts.facts().nodes()).hasSize(30);
    assertThat(runs).hasSizeLessThanOrEqualTo(8);
  }

  @Test
  void entityAnnotationWithANameIsOneEntity() {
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
}
