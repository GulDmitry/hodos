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
    assertThat(runs).hasSizeLessThanOrEqualTo(5);
  }
}
