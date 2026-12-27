package dev.hodos.core.org.render;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class AggregatesTest {

  private final Span at = new Span("shop/A.java", 1, 1);
  private final Node order =
      new Node(new CanonicalId("#entity:Order"), NodeKind.ENTITY, "code", at);
  private final Node place =
      new Node(new CanonicalId("#operation:Place"), NodeKind.OPERATION, "code", at);
  private final Node cancel =
      new Node(new CanonicalId("#operation:Cancel"), NodeKind.OPERATION, "code", at);

  @Test
  void factWithAnEdgeToAnEntityBelongsToThatEntity() {
    Edge reads = new Edge(place.id(), EdgeKind.DEPENDS_ON, order.id(), at, "", "");

    Aggregates aggregates =
        new Aggregates(new Graph(List.of(order, place), List.of(reads), List.of()));

    assertThat(aggregates.of(place)).isEqualTo("Order");
  }

  @Test
  void factWithAnEdgeFromAnEntityBelongsToThatEntity() {
    Edge reads = new Edge(order.id(), EdgeKind.DEPENDS_ON, place.id(), at, "", "");

    Aggregates aggregates =
        new Aggregates(new Graph(List.of(order, place), List.of(reads), List.of()));

    assertThat(aggregates.of(place)).isEqualTo("Order");
  }

  @Test
  void factLinkedOnlyToAnotherFactBelongsToNoAggregate() {
    Edge reads = new Edge(place.id(), EdgeKind.DEPENDS_ON, cancel.id(), at, "", "");

    Aggregates aggregates =
        new Aggregates(new Graph(List.of(place, cancel), List.of(reads), List.of()));

    assertThat(aggregates.of(place)).isEmpty();
    assertThat(aggregates.of(cancel)).isEmpty();
  }

  @Test
  void fieldNamedWithOneLeadingDotBelongsToTheEntityItsEdgeNames() {
    Node status =
        new Node(
            new CanonicalId("#field:status"),
            NodeKind.FIELD,
            "code",
            at,
            new TreeMap<>(Map.of("display", ".status")));
    Edge of = new Edge(status.id(), EdgeKind.PART_OF, order.id(), at, "", "");

    Aggregates aggregates =
        new Aggregates(new Graph(List.of(order, status), List.of(of), List.of()));

    assertThat(aggregates.of(status)).isEqualTo("Order");
  }
}
