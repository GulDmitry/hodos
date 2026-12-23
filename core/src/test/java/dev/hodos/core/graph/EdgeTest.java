package dev.hodos.core.graph;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class EdgeTest {

  @Test
  void edgesDifferingOnlyInTheirAttributesAreUnequalAndNeverOrderedAsEqual() {
    Edge newer =
        new Edge(
            new CanonicalId("billing#D7"),
            EdgeKind.SUPERSEDES,
            new CanonicalId("billing#D3"),
            new Span("billing/05-decisions.md", 11, 11),
            "D3",
            "D3",
            true,
            new TreeMap<>(Map.of("precedence", "newer-wins")));
    Edge older =
        new Edge(
            new CanonicalId("billing#D7"),
            EdgeKind.SUPERSEDES,
            new CanonicalId("billing#D3"),
            new Span("billing/05-decisions.md", 11, 11),
            "D3",
            "D3",
            true,
            new TreeMap<>(Map.of("precedence", "older-wins")));

    assertThat(newer).isNotEqualTo(older);
    assertThat(newer.compareTo(older)).isNegative();
    assertThat(older.compareTo(newer)).isPositive();
  }
}
