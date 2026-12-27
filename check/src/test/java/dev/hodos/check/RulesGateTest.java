package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.Shapes;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class RulesGateTest {

  @Test
  void violationOfOneNodeIsReportedAtItsSpanNamingTheNodeAndTheShape() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("orders#requirement:list"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/orders/spec.md", 7, 12))
                .build(),
            Set.of());
    RulesGate gate =
        new RulesGate(
            new TreeMap<>(Map.of("rules/terms.ttl", "shapes")),
            _ ->
                _ ->
                    List.of(
                        new Shapes.Violation(
                            new CanonicalId("orders#requirement:list"),
                            "ex:MentionsATerm",
                            "rules/terms.ttl",
                            "names no term")));

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "rules",
                "specs/orders/spec.md",
                7,
                "requirement `orders#requirement:list` breaks shape `ex:MentionsATerm` of"
                    + " `rules/terms.ttl`: names no term"));
  }

  @Test
  void violationOfValueNoNodeHoldsIsReportedAtTheRuleFile() {
    FakeSpecTree tree = new FakeSpecTree(new TestGraphBuilder().build(), Set.of());
    RulesGate gate =
        new RulesGate(
            new TreeMap<>(Map.of("rules/titles.ttl", "shapes")),
            _ ->
                _ ->
                    List.of(
                        new Shapes.Violation(
                            new CanonicalId("A very long title"),
                            "ex:ShortTitle",
                            "rules/titles.ttl",
                            "too long")));

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "rules",
                "rules/titles.ttl",
                1,
                "`A very long title` breaks shape `ex:ShortTitle` of `rules/titles.ttl`:"
                    + " too long"));
  }

  @Test
  void noShapeConfiguredReportsNothingAndBuildsNoRdfRunner() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder().node("orders#requirement:list", NodeKind.REQUIREMENT).build(),
            Set.of());
    List<String> built = new ArrayList<>();
    RulesGate gate =
        new RulesGate(
            new TreeMap<>(),
            _ -> {
              built.add("runner");
              return _ -> List.of();
            });

    GateResult result = gate.run(tree);

    assertThat(result).isEqualTo(GateResult.of(List.of()));
    assertThat(built).isEmpty();
  }

  @Test
  void theGateIsNamedRules() {
    assertThat(new RulesGate(new TreeMap<>(), _ -> _ -> List.of()).id()).isEqualTo("rules");
  }
}
