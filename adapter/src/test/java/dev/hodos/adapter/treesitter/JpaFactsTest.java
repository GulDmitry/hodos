package dev.hodos.adapter.treesitter;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.layer.FieldFact;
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
  void enumIsAValueSetOfItsConstants() {
    JpaFacts facts =
        new JpaFacts(
            new TreeSitterQueries(),
            new TreeMap<>(Map.of("Status.java", "enum Status { OPEN, CLOSED }\n")));

    assertThat(facts.facts().nodes())
        .singleElement()
        .satisfies(node -> assertThat(FieldFact.valuesOf(node)).containsExactly("OPEN", "CLOSED"));
  }
}
