package dev.hodos.core.org.render;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class FactTest {

  @Test
  void factOfOneNodeNamesItAfterItsIdFileAndDescription() {
    Node order =
        new Node(
            new CanonicalId("#entity:Order"),
            NodeKind.ENTITY,
            "code",
            new Span("shop/Order.java", 3, 9),
            new TreeMap<>(Map.of("description", "An order")));

    Fact fact = Fact.of(order, "Order");

    assertThat(fact)
        .isEqualTo(
            new Fact(
                "#entity:Order", NodeKind.ENTITY, "Order", "shop/Order.java", "An order", "Order"));
  }
}
