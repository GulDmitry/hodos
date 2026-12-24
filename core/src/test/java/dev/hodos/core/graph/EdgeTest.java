package dev.hodos.core.graph;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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

  @ParameterizedTest
  @CsvSource({"true, true", "false, false", "yes, false"})
  void edgeDeclaresItsTargetOnlyWhenItsDeclaresAttributeIsTrue(String value, boolean declares) {
    Edge edge =
        new Edge(
            new CanonicalId("openspec/changes#change:abc-42"),
            EdgeKind.SPECIFIES,
            new CanonicalId("routes#requirement:a-route-is-new"),
            new Span("openspec/changes/abc-42/specs/routes/spec.md", 3, 3),
            "A route is new",
            "A route is new",
            false,
            new TreeMap<>(Map.of(Edge.DECLARES, value)));

    assertThat(edge.declares()).isEqualTo(declares);
  }
}
