package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.config.Budgets;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.model.Finding;
import dev.hodos.core.tree.Code;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.FencedBlock;
import dev.hodos.core.tree.FrontMatter;
import dev.hodos.core.tree.Passage;
import dev.hodos.core.tree.Text;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class SizeGateTest {

  private final SizeGate gate = new SizeGate(new Budgets(200, 40, 8));

  @Test
  void specOfTwoHundredThirtyOneLinesOverBudgetOfTwoHundredNamesBoth() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("specs/check/spec.md"),
                    NodeKind.DOCUMENT,
                    new Span("specs/check/spec.md", 1, 231))
                .build(),
            Set.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "size",
                "specs/check/spec.md",
                1,
                "page `specs/check/spec.md` holds 231 lines, over its budget of 200"));
  }

  @Test
  void pageAndNodeAtTheirBudgetsAndLongSectionGiveNothing() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(new CanonicalId("a.md"), NodeKind.DOCUMENT, new Span("a.md", 1, 200))
                .node(new CanonicalId("a.md#r1"), NodeKind.REQUIREMENT, new Span("a.md", 1, 1))
                .node(new CanonicalId("a.md#all"), NodeKind.SECTION, new Span("a.md", 2, 300))
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.REQUIREMENT),
            Map.of(),
            Map.of("a.md", "| R1 | Forty characters fill this row. |\nab\n"));

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void requirementRowPastNodeBudgetNamesMeasuredValueAndBudget() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(new CanonicalId("rules.md"), NodeKind.DOCUMENT, new Span("rules.md", 1, 3))
                .node(
                    new CanonicalId("rules.md#R1"),
                    NodeKind.REQUIREMENT,
                    new Span("rules.md", 2, 2))
                .node(
                    new CanonicalId("rules.md#R2"),
                    NodeKind.REQUIREMENT,
                    new Span("rules.md", 3, 3))
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.REQUIREMENT),
            Map.of(),
            Map.of(
                "rules.md",
                """
                | Id | Text |
                | R1 | An order is paid once and refunded at most once, in full. |
                | R2 | Short. |
                """));

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "size",
                "rules.md",
                2,
                "requirement `rules.md#R1` holds 66 characters, over its budget of 40"));
  }

  @Test
  void longClassNamedByRequirementGivesNothingForItsCodeSymbol() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("#code:Order"),
                    NodeKind.CODE_SYMBOL,
                    new Span("src/Order.java", 1, 1))
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.CODE_SYMBOL),
            Map.of(),
            Map.of(
                "src/Order.java",
                "record Order(String id, String customer, String note, int total, int paid) {}\n"));

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void requirementCountsItsOwnLinesAndNotThoseOfTheScenarioNestedInIt() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(new CanonicalId("spec.md"), NodeKind.DOCUMENT, new Span("spec.md", 1, 5))
                .node(
                    new CanonicalId("check#requirement:r"),
                    NodeKind.REQUIREMENT,
                    new Span("spec.md", 1, 5))
                .node(
                    new CanonicalId("check#requirement:r/s"),
                    NodeKind.SCENARIO,
                    new Span("spec.md", 3, 5))
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.REQUIREMENT, NodeKind.SCENARIO),
            Map.of(),
            Map.of(
                "spec.md",
                """
                ### Requirement: R
                A page SHALL hold.
                #### Scenario: S
                - **WHEN** a page holds
                - **THEN** nothing is reported
                """));

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "size",
                "spec.md",
                3,
                "scenario `check#requirement:r/s` holds 69 characters, over its budget of 40"));
  }

  @ParameterizedTest
  @CsvSource({"4, 0", "3, 1"})
  void changeThatIsItsWholePageIsMeasuredByThePageBudgetAlone(int lastLine, int findings) {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("changes/abc-42/proposal.md"),
                    NodeKind.DOCUMENT,
                    new Span("changes/abc-42/proposal.md", 1, 5))
                .node(
                    new CanonicalId("changes#change:abc-42"),
                    NodeKind.CHANGE,
                    new Span("changes/abc-42/proposal.md", 1, lastLine))
                .node(
                    new CanonicalId("changes/abc-42/proposal.md#why"),
                    NodeKind.SECTION,
                    new Span("changes/abc-42/proposal.md", 2, 2))
                .build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.CHANGE),
            Map.of(),
            Map.of(
                "changes/abc-42/proposal.md",
                """
                # Add a route
                ## Why
                A route is missing, so a reader cannot reach the page at all.
                It is added.

                """));

    assertThat(gate.run(tree).findings()).hasSize(findings);
  }

  @Test
  void sentencePastWordBudgetNamesItsLineOpeningAndCount() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder().document("a.md", "intro", "usage").build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT),
            Map.of(
                "a.md",
                new DocumentTree(
                    "a.md",
                    Optional.empty(),
                    List.of(
                        new Passage(
                            List.of(
                                new Text(
                                    "Exactly eight words stand in this sentence here."
                                        + " Then a sentence that runs on past ",
                                    new Span("a.md", 4, 4)),
                                new Code("the budget", new Span("a.md", 5, 5)),
                                new Text(" of eight words.", new Span("a.md", 5, 5))),
                            new Span("a.md", 4, 5))))),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "size",
                "a.md",
                4,
                "sentence `Then a sentence that runs on …` holds 11 words, over its budget of 8"));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "Start › Guides › Using › Change course teaches the flow",
        "Slice 1.4 → 3.1 → 3.2 → 3.3 → 4.1 → done",
        "Reads: any readable format · Writes: any writable format · Memory: one record",
        "Kind: unit tests and the plumbing\nHolds: the one list of two readers\nwritten: an old"
      })
  void keyLinesSeparatorsAndMiddleDotFieldsGiveNoSentenceOverBudget(String text) {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder().document("a.md").build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT),
            Map.of(
                "a.md",
                new DocumentTree(
                    "a.md",
                    Optional.empty(),
                    List.of(
                        new Passage(
                            List.of(new Text(text, new Span("a.md", 4, 4))),
                            new Span("a.md", 4, 4))))),
            Map.of());

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void longSentenceInFencedBlockGivesNothing() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder().document("a.md").build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT),
            Map.of(
                "a.md",
                new DocumentTree(
                    "a.md",
                    Optional.empty(),
                    List.of(
                        new FrontMatter(
                            new TreeMap<>(
                                Map.of(
                                    "summary",
                                    List.of("one two three four five six seven eight nine ten"))),
                            new Span("a.md", 1, 1)),
                        new FencedBlock(
                            "text",
                            "one two three four five six seven eight nine ten eleven twelve\n",
                            new Span("a.md", 2, 4))))),
            Map.of());

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void theGateIsNamedSize() {
    assertThat(gate.id()).isEqualTo("size");
  }
}
