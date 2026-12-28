package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Span;
import dev.hodos.core.layer.FieldFact;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class FieldTypeConflictsTest {

  @Test
  void whenTwoMountsTypeOneFieldDifferentlyThenTheLastMountIsReported() {
    Graph graph =
        new TestLayerBuilder()
            .repository("api")
            .repository("legacy")
            .integerField("jpa", "orders", "total", new Span("api/src/Order.src", 8, 8))
            .textField("doctrine", "orders", "total", false, new Span("legacy/src/Order.php", 5, 5))
            .build();

    assertThat(FieldTypeConflicts.of(graph))
        .containsExactly(
            new Finding(
                "fields",
                "legacy/src/Order.php",
                5,
                "field `orders.total` is integer in mount `api` and text in mount `legacy`"));
  }

  @Test
  void whenTwoMountsTypeOneFieldTheSameThenNothingIsReported() {
    Graph graph =
        new TestLayerBuilder()
            .repository("api")
            .repository("legacy")
            .integerField("jpa", "orders", "total", new Span("api/src/Order.src", 8, 8))
            .integerField("doctrine", "orders", "total", new Span("legacy/src/Order.php", 5, 5))
            .build();

    assertThat(FieldTypeConflicts.of(graph)).isEmpty();
  }

  @Test
  void whenOneMountLeavesTheFieldUntypedThenNothingIsReported() {
    Graph graph =
        new TestLayerBuilder()
            .repository("api")
            .repository("legacy")
            .integerField("jpa", "orders", "total", new Span("api/src/Order.src", 8, 8))
            .node(
                new FieldFact(
                        "doctrine",
                        "orders",
                        "total",
                        Optional.empty(),
                        false,
                        new Span("legacy/src/Order.php", 5, 5))
                    .node())
            .build();

    assertThat(FieldTypeConflicts.of(graph)).isEmpty();
  }
}
