package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ShapeGateTest {

  private final ShapeGate gate = new ShapeGate();

  @Test
  void requirementFollowedByNoScenarioIsNamed() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("links#requirement:a-link-reaches-a-file"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/links/spec.md", 8, 10))
                .node(
                    new CanonicalId("links#requirement:an-anchor-reaches-a-heading"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/links/spec.md", 11, 16))
                .node(
                    new CanonicalId("links#requirement:an-anchor-reaches-a-heading/a-missing-one"),
                    NodeKind.SCENARIO,
                    new Span("specs/links/spec.md", 14, 16),
                    Map.of("when", "a page links a missing anchor", "then", "one finding"))
                .node(
                    new CanonicalId("pages#requirement:a-page-is-reached"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/pages/spec.md", 14, 16))
                .node(
                    new CanonicalId("pages#scenario:a-row-of-its-own"),
                    NodeKind.SCENARIO,
                    new Span("specs/pages/spec.md", 14, 14),
                    Map.of("when", "a row is read", "then", "one node"))
                .node(
                    new CanonicalId("other#scenario:a-line-elsewhere"),
                    NodeKind.SCENARIO,
                    new Span("specs/other/spec.md", 9, 9),
                    Map.of("when", "a line is read", "then", "one node"))
                .build(),
            Set.of(),
            Set.of(NodeKind.REQUIREMENT, NodeKind.SCENARIO),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree))
        .isEqualTo(
            GateResult.of(
                List.of(
                    new Finding(
                        "shape",
                        "specs/links/spec.md",
                        8,
                        "requirement `links#requirement:a-link-reaches-a-file` holds no scenario"),
                    new Finding(
                        "shape",
                        "specs/pages/spec.md",
                        14,
                        "requirement `pages#requirement:a-page-is-reached` holds no scenario"))));
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "when | a page links a missing file | no THEN",
        "then | one finding names the link | no WHEN",
        "title | A broken link | no WHEN and no THEN"
      })
  void scenarioLackingWhenOrThenIsNamedWithTheClauseItLacks(
      String field, String clause, String missing) {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("links#requirement:a/a-broken-link"),
                    NodeKind.SCENARIO,
                    new Span("specs/links/spec.md", 11, 13),
                    Map.of(field, clause))
                .node(
                    new CanonicalId("links#requirement:a/a-missing-heading"),
                    NodeKind.SCENARIO,
                    new Span("specs/links/spec.md", 15, 17),
                    Map.of("when", "an anchor names no heading", "then", "one finding"))
                .build(),
            Set.of(),
            Set.of(NodeKind.REQUIREMENT, NodeKind.SCENARIO),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "shape",
                "specs/links/spec.md",
                11,
                "scenario `links#requirement:a/a-broken-link` holds " + missing));
  }

  @Test
  void specWithoutPurposeIsNamed() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("links#capability:links"),
                    NodeKind.CAPABILITY,
                    new Span("specs/links/spec.md", 1, 20))
                .node(
                    new CanonicalId("pages#capability:pages"),
                    NodeKind.CAPABILITY,
                    new Span("specs/pages/spec.md", 1, 20),
                    Map.of("purpose", " "))
                .node(
                    new CanonicalId("check#capability:check"),
                    NodeKind.CAPABILITY,
                    new Span("specs/check/spec.md", 1, 20),
                    Map.of("purpose", "Holds the gates."))
                .build(),
            Set.of(),
            Set.of(NodeKind.CAPABILITY, NodeKind.SCENARIO),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "shape",
                "specs/links/spec.md",
                1,
                "capability `links#capability:links` holds no Purpose"),
            new Finding(
                "shape",
                "specs/pages/spec.md",
                1,
                "capability `pages#capability:pages` holds no Purpose"));
  }

  @Test
  void profileWithoutScenarioKindGivesNothingAndOneNotice() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("rules.md#R1"),
                    NodeKind.REQUIREMENT,
                    new Span("rules.md", 3, 3))
                .node(
                    new CanonicalId("rules.md#R2"),
                    NodeKind.REQUIREMENT,
                    new Span("rules.md", 4, 4))
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.REQUIREMENT),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree))
        .isEqualTo(
            new GateResult(
                List.of(),
                List.of("the profile gives no scenarios, so no requirement was checked for one")));
  }

  @Test
  void theGateIsNamedShape() {
    assertThat(gate.id()).isEqualTo("shape");
  }

  @Test
  void formatWhoseNodesCarryNoClauseOrPurposeFieldGivesNothingAndOneNoticeEach() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("rules.md#S1"),
                    NodeKind.SCENARIO,
                    new Span("rules.md", 3, 3),
                    Map.of("title", "An order is paid"))
                .node(
                    new CanonicalId("rules.md#C1"), NodeKind.CAPABILITY, new Span("rules.md", 1, 9))
                .build(),
            Set.of(),
            Set.of(NodeKind.CAPABILITY, NodeKind.SCENARIO),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree))
        .isEqualTo(
            new GateResult(
                List.of(),
                List.of(
                    "no scenario carries the field `when` or `then`, so no clause was checked",
                    "no capability carries the field `purpose`, so no Purpose was checked")));
  }
}
