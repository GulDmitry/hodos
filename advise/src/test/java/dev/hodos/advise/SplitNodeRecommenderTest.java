package dev.hodos.advise;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.finding.Finding;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.tree.Cell;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Heading;
import dev.hodos.core.tree.Passage;
import dev.hodos.core.tree.Row;
import dev.hodos.core.tree.Table;
import dev.hodos.core.tree.Text;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SplitNodeRecommenderTest {

  private final SplitNodeRecommender recommender = new SplitNodeRecommender(_ -> false);

  @Test
  void pagePastItsBudgetHoldingFortyDecisionTablesIsAdvisedOneAnchorPerDecision() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("decisions.md", 801)
                .node("decisions.md", "decisions", NodeKind.SECTION, 1, 801)
                .numbered("decisions.md", "D", NodeKind.DECISION, 40, 20)
                .build(),
            Map.of());

    List<Recommendation> advised =
        recommender.recommend(
            tree,
            List.of(
                new Finding(
                    "size",
                    "decisions.md",
                    1,
                    "page `decisions.md` holds 801 lines, over its budget of 500")));

    assertThat(advised)
        .extracting(
            Recommendation::kind,
            Recommendation::targets,
            recommendation -> recommendation.evidence().measured())
        .containsExactly(tuple("split-node", List.of("decisions.md"), false));
    assertThat(advised)
        .singleElement()
        .extracting(Recommendation::change)
        .asString()
        .startsWith(
            "give each part of `decisions.md` its own heading, one anchor each:"
                + " `decisions.md#D1`, `decisions.md#D2`, `decisions.md#D3`,")
        .endsWith(", `decisions.md#D39`, `decisions.md#D40`")
        .doesNotContain("`decisions.md#decisions`");
    assertThat(advised)
        .flatExtracting(Recommendation::clears)
        .containsExactly(
            "decisions.md:1: page `decisions.md` holds 801 lines, over its budget of 500");
  }

  @Test
  void pageWhosePartsOpenWithTheirOwnHeadingsIsAdvisedToMoveThemToPagesOfTheirOwn() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("a.md", 900)
                .node("a.md", "a", NodeKind.CAPABILITY, 1, 900)
                .node("a.md", "purpose", NodeKind.SECTION, 1, 1)
                .node("a.md", "R1", NodeKind.REQUIREMENT, 2, 400)
                .node("a.md", "S1", NodeKind.SCENARIO, 300, 400)
                .node("a.md", "R2", NodeKind.REQUIREMENT, 401, 900)
                .build(),
            Map.of(
                "a.md",
                new DocumentTree(
                    "a.md",
                    Optional.empty(),
                    List.of(
                        new Heading(3, List.of(), new Span("a.md", 2, 2)),
                        new Heading(3, List.of(), new Span("a.md", 401, 401))))));

    List<Recommendation> advised =
        recommender.recommend(
            tree,
            List.of(
                new Finding(
                    "size", "a.md", 1, "page `a.md` holds 900 lines, over its budget of 500")));

    assertThat(advised)
        .extracting(Recommendation::change)
        .containsExactly("move the parts of `a.md` to pages of their own: `a.md#R1`, `a.md#R2`");
  }

  @Test
  void pageWithOnlyOnePartHeadedIsAdvisedHeadingForEachPart() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("a.md", 900)
                .node("a.md", "R1", NodeKind.REQUIREMENT, 2, 400)
                .node("a.md", "R2", NodeKind.REQUIREMENT, 401, 900)
                .build(),
            Map.of(
                "a.md",
                new DocumentTree(
                    "a.md",
                    Optional.empty(),
                    List.of(
                        new Passage(List.of(), new Span("a.md", 401, 401)),
                        new Heading(3, List.of(), new Span("a.md", 2, 2)),
                        new Heading(3, List.of(), new Span("a.md", 405, 405))))));

    List<Recommendation> advised =
        recommender.recommend(
            tree,
            List.of(
                new Finding(
                    "size", "a.md", 1, "page `a.md` holds 900 lines, over its budget of 500")));

    assertThat(advised)
        .extracting(Recommendation::change)
        .containsExactly(
            "give each part of `a.md` its own heading, one anchor each: `a.md#R1`, `a.md#R2`");
  }

  @Test
  void pageOfSectionsAloneIsDividedAtItsSections() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("a.md", 900)
                .node("a.md", "one", NodeKind.SECTION, 1, 400)
                .node("a.md", "two", NodeKind.SECTION, 401, 900)
                .build(),
            Map.of());

    List<Recommendation> advised =
        recommender.recommend(
            tree,
            List.of(
                new Finding(
                    "size", "a.md", 1, "page `a.md` holds 900 lines, over its budget of 500")));

    assertThat(advised)
        .extracting(Recommendation::change)
        .containsExactly(
            "give each part of `a.md` its own heading, one anchor each: `a.md#one`, `a.md#two`");
  }

  @Test
  void requirementPastItsBudgetIsDividedAtItsOwnSentencesNotAtItsHeadingOrScenarios() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("a.md", 9)
                .node("a.md", "R1", NodeKind.REQUIREMENT, 3, 9)
                .node("a.md", "S1", NodeKind.SCENARIO, 5, 6)
                .node("a.md", "S2", NodeKind.SCENARIO, 7, 9)
                .build(),
            Map.of(
                "a.md",
                new DocumentTree(
                    "a.md",
                    Optional.empty(),
                    List.of(
                        new Heading(
                            3,
                            List.of(new Text("Requirement: Zero", new Span("a.md", 3, 3))),
                            new Span("a.md", 3, 3)),
                        new Passage(
                            List.of(
                                new Text("One stop here. Two stop here.", new Span("a.md", 4, 4))),
                            new Span("a.md", 4, 4)),
                        new Passage(
                            List.of(new Text("Three stop here.", new Span("a.md", 5, 5))),
                            new Span("a.md", 5, 5))))));

    List<Recommendation> advised =
        recommender.recommend(
            tree,
            List.of(
                new Finding(
                    "size",
                    "a.md",
                    3,
                    "requirement `a.md#R1` holds 1500 characters, over its budget of 1200")));

    assertThat(advised)
        .extracting(Recommendation::change)
        .containsExactly("divide `a.md#R1` at its sentences opening `Two stop here. …`");
  }

  @Test
  void requirementRowPastTheNodeBudgetIsAdvisedTheSentencesOfItsStatementCellAlone() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("a.md", 9)
                .node("a.md", "R1", NodeKind.REQUIREMENT, 3, 3)
                .build(),
            Map.of(
                "a.md",
                new DocumentTree(
                    "a.md",
                    Optional.empty(),
                    List.of(
                        new Passage(
                            List.of(new Text("Before it all.", new Span("a.md", 1, 1))),
                            new Span("a.md", 1, 1)),
                        new Table(
                            new Row(List.of(), new Span("a.md", 2, 2)),
                            List.of(
                                new Row(
                                    List.of(
                                        new Cell(
                                            List.of(new Text("R1", new Span("a.md", 3, 3))),
                                            new Span("a.md", 3, 3)),
                                        new Cell(
                                            List.of(
                                                new Text(
                                                    "A call SHALL be sent. Then the insurer"
                                                        + " answers in a day. Last the broker"
                                                        + " reads it.",
                                                    new Span("a.md", 3, 3))),
                                            new Span("a.md", 3, 3)),
                                        new Cell(
                                            List.of(new Text("Done.", new Span("a.md", 3, 3))),
                                            new Span("a.md", 3, 3))),
                                    new Span("a.md", 3, 3))),
                            new Span("a.md", 2, 3))))));

    List<Recommendation> advised =
        recommender.recommend(
            tree,
            List.of(
                new Finding(
                    "size",
                    "a.md",
                    3,
                    "requirement `a.md#R1` holds 1500 characters, over its budget of 1200")));

    assertThat(advised)
        .extracting(Recommendation::targets, Recommendation::change)
        .containsExactly(
            tuple(
                List.of("a.md#R1"),
                "divide `a.md#R1` at its sentences opening `Then the insurer answers …`,"
                    + " `Last the broker reads …`"));
  }

  @Test
  void pagePastItsBudgetWithoutTwoPartsOnLinesOfTheirOwnIsAdvisedNoSplit() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("none.md", 900)
                .document("shared.md", 900)
                .node("shared.md", "R1", NodeKind.REQUIREMENT, 3, 3)
                .node("shared.md", "R2", NodeKind.REQUIREMENT, 3, 3)
                .node("shared.md", "R3", NodeKind.REQUIREMENT, 4, 900)
                .document("touching.md", 900)
                .node("touching.md", "R1", NodeKind.REQUIREMENT, 2, 400)
                .node("touching.md", "R2", NodeKind.REQUIREMENT, 400, 900)
                .document("overlap.md", 900)
                .node("overlap.md", "R1", NodeKind.REQUIREMENT, 2, 500)
                .node("overlap.md", "R2", NodeKind.REQUIREMENT, 400, 900)
                .build(),
            Map.of(
                "none.md",
                new DocumentTree(
                    "none.md",
                    Optional.empty(),
                    List.of(
                        new Passage(
                            List.of(
                                new Text(
                                    "One stop here. Two stop here.", new Span("none.md", 3, 3))),
                            new Span("none.md", 3, 3))))));

    List<Recommendation> advised =
        recommender.recommend(
            tree,
            List.of(
                new Finding("size", "none.md", 1, "page `none.md` holds 900 lines, over 500"),
                new Finding("size", "shared.md", 1, "page `shared.md` holds 900 lines, over 500"),
                new Finding(
                    "size", "touching.md", 1, "page `touching.md` holds 900 lines, over 500"),
                new Finding(
                    "size", "overlap.md", 1, "page `overlap.md` holds 900 lines, over 500")));

    assertThat(advised)
        .extracting(Recommendation::targets)
        .doesNotContain(
            List.of("none.md"),
            List.of("shared.md"),
            List.of("touching.md"),
            List.of("overlap.md"));
  }

  @Test
  void requirementSharingItsLinesWithAnotherIsAdvisedItsOwnRowOrHeading() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("a.md", 9)
                .node("a.md", "R1", NodeKind.REQUIREMENT, 3, 4)
                .node("a.md", "R2", NodeKind.REQUIREMENT, 3, 4)
                .node("a.md", "R3", NodeKind.REQUIREMENT, 5, 6)
                .build(),
            Map.of());

    List<Recommendation> advised = recommender.recommend(tree, List.of());

    assertThat(advised)
        .extracting(Recommendation::targets, Recommendation::change, Recommendation::clears)
        .containsExactly(
            tuple(
                List.of("a.md#R1", "a.md#R2"),
                "give each of `a.md#R1`, `a.md#R2` a row or heading of its own",
                List.of("`open` returns `a.md#R1`, `a.md#R2` only together")));
  }

  @Nested
  class Exempt {

    private final SplitNodeRecommender recommender = new SplitNodeRecommender(_ -> false);

    @Test
    void requirementsSharingLinesOnPageExemptFromSizeAreAdvisedNothing() {
      FakeSpecTree tree =
          new FakeSpecTree(
              new TestGraphBuilder()
                  .node("a.md", "R1", NodeKind.REQUIREMENT, 3, 3)
                  .node("a.md", "R2", NodeKind.REQUIREMENT, 3, 3)
                  .node("b.md", "R3", NodeKind.REQUIREMENT, 3, 3)
                  .node("b.md", "R4", NodeKind.REQUIREMENT, 3, 3)
                  .build(),
              Map.of());

      List<Recommendation> advised =
          new SplitNodeRecommender(
                  finding -> "size".equals(finding.gate()) && "b.md".equals(finding.path()))
              .recommend(tree, List.of());

      assertThat(advised)
          .extracting(Recommendation::targets)
          .containsExactly(List.of("a.md#R1", "a.md#R2"));
    }

    @Test
    void findingOfAnotherGateOfSentenceOrOfNodeHoldingOneOwnSentenceGivesNothing() {
      FakeSpecTree tree =
          new FakeSpecTree(
              new TestGraphBuilder()
                  .document("a.md", 900)
                  .node("a.md", "R1", NodeKind.REQUIREMENT, 2, 3)
                  .build(),
              Map.of(
                  "a.md",
                  new DocumentTree(
                      "a.md",
                      Optional.empty(),
                      List.of(
                          new Heading(
                              3,
                              List.of(new Text("Requirement: One", new Span("a.md", 2, 2))),
                              new Span("a.md", 2, 2)),
                          new Passage(
                              List.of(new Text("One stop here.", new Span("a.md", 3, 3))),
                              new Span("a.md", 3, 3))))));

      List<Recommendation> advised =
          recommender.recommend(
              tree,
              List.of(
                  new Finding("links", "a.md", 1, "page `a.md` holds 900 lines"),
                  new Finding("size", "a.md", 1, "sentence `One two …` holds 50 words"),
                  new Finding("size", "a.md", 2, "requirement `a.md#R1` holds 1500 characters")));

      assertThat(advised).isEmpty();
    }

    @Test
    void oversizedPageReportedByAnotherGateIsAdvisedNoSplit() {
      FakeSpecTree tree =
          new FakeSpecTree(
              new TestGraphBuilder()
                  .document("decisions.md", 801)
                  .node("decisions.md", "decisions", NodeKind.SECTION, 1, 801)
                  .numbered("decisions.md", "D", NodeKind.DECISION, 40, 20)
                  .build(),
              Map.of());

      assertThat(
              recommender.recommend(
                  tree,
                  List.of(
                      new Finding(
                          "links",
                          "decisions.md",
                          1,
                          "page `decisions.md` holds 801 lines, over its budget of 500"))))
          .isEmpty();
    }
  }
}
