package dev.hodos.advise;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.advise.Recommendation;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.tree.Cell;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Row;
import dev.hodos.core.tree.Table;
import dev.hodos.core.tree.Text;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class OneSourceRecommenderTest {

  @Test
  void twoTablesLinkingTheSamePartsAreAdvisedNamingBothAndTheOneToGenerateFrom() {
    TestGraphBuilder graph =
        new TestGraphBuilder()
            .document("a.md", 9)
            .document("b.md", 9)
            .document("readme.md", 2)
            .link("readme.md", "b.md")
            .written("readme.md", 1, EdgeKind.MENTIONS, "a.md", "a.md")
            .written("readme.md", 2, EdgeKind.MENTIONS, "a.md", "a.md")
            .written("c.md", 4, EdgeKind.LINKS, "p9.md", "p9.md")
            .written("a.md", 4, EdgeKind.MENTIONS, "p8.md", "p8.md")
            .written("b.md", 4, EdgeKind.MENTIONS, "p8.md", "p8.md")
            .written("a.md", 8, EdgeKind.LINKS, "p7.md", "p7.md")
            .written("b.md", 8, EdgeKind.LINKS, "p7.md", "p7.md");
    List.of("a.md", "b.md")
        .forEach(page ->
            graph
                .written(page, 4, EdgeKind.LINKS, "p1.md", "p1.md")
                .written(page, 5, EdgeKind.LINKS, "p2.md", "p2.md")
                .written(page, 6, EdgeKind.LINKS, "p3.md", "p3.md"));
    Table table =
        new Table(new Row(List.of(), new Span("x.md", 3, 3)), List.of(), new Span("x.md", 3, 6));

    List<Recommendation> advised =
        new OneSourceRecommender()
            .recommend(
                new FakeSpecTree(
                    graph.build(),
                    Map.of(
                        "a.md", new DocumentTree("a.md", Optional.empty(), List.of(table)),
                        "b.md", new DocumentTree("b.md", Optional.empty(), List.of(table)))),
                List.of());

    assertThat(advised)
        .extracting(Recommendation::targets, Recommendation::change)
        .containsExactly(
            tuple(
                List.of("b.md:3", "a.md:3"),
                "generate the table at `a.md:3` from the one at `b.md:3`: each links the same 3"
                    + " pages"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"12", "12345678901234567890"})
  void countColumnOfAnyLengthThatDriftedFromTheGraphIsAdvisedToBeGenerated(String said) {
    TestGraphBuilder graph =
        new TestGraphBuilder()
            .document("index.md", 4)
            .document("a.md", 60)
            .numbered("a.md", "R", NodeKind.REQUIREMENT, 19, 3)
            .written("index.md", 3, EdgeKind.LINKS, "a.md", "a.md");
    Table table =
        new Table(
            new Row(
                List.of(
                    new Cell(
                        List.of(new Text("Part", new Span("index.md", 1, 1))),
                        new Span("index.md", 1, 1)),
                    new Cell(
                        List.of(new Text("Requirements", new Span("index.md", 1, 1))),
                        new Span("index.md", 1, 1))),
                new Span("index.md", 1, 1)),
            List.of(
                new Row(
                    List.of(
                        new Cell(
                            List.of(new Text("a", new Span("index.md", 3, 3))),
                            new Span("index.md", 3, 3)),
                        new Cell(
                            List.of(new Text(said, new Span("index.md", 3, 3))),
                            new Span("index.md", 3, 3))),
                    new Span("index.md", 3, 3))),
            new Span("index.md", 1, 3));

    List<Recommendation> advised =
        new OneSourceRecommender()
            .recommend(
                new FakeSpecTree(
                    graph.build(),
                    Map.of(
                        "index.md",
                        new DocumentTree("index.md", Optional.empty(), List.of(table)))),
                List.of());

    assertThat(advised)
        .extracting(Recommendation::change)
        .containsExactly(
            "generate the `Requirements` column of the table at `index.md:1` from the graph:"
                + " `a.md` says "
                + said
                + ", the graph counts 19");
  }

  @Test
  void termDefinedInTwoFilesIsAdvisedOneDefinitionInTheGlossaryHoldingMost() {
    TestGraphBuilder graph =
        new TestGraphBuilder()
            .node("glossary.md", "term:Session", NodeKind.TERM, 2, 2)
            .node("glossary.md", "term:Token", NodeKind.TERM, 3, 3)
            .node("specs/auth.md", "term:session", NodeKind.TERM, 4, 4);

    List<Recommendation> advised =
        new OneSourceRecommender().recommend(new FakeSpecTree(graph.build(), Map.of()), List.of());

    assertThat(advised)
        .extracting(Recommendation::change)
        .containsExactly(
            "define `session` once, in `glossary.md`, and link it from `specs/auth.md`");
  }

  @Test
  void twoTablesOnOnePageLinkingTheSamePartsAreAdvisedNothing() {
    TestGraphBuilder graph = new TestGraphBuilder().document("a.md", 20);
    List.of(4, 14)
        .forEach(first ->
            graph
                .written("a.md", first, EdgeKind.LINKS, "p1.md", "p1.md")
                .written("a.md", first + 1, EdgeKind.LINKS, "p2.md", "p2.md")
                .written("a.md", first + 2, EdgeKind.LINKS, "p3.md", "p3.md"));
    Table top =
        new Table(new Row(List.of(), new Span("a.md", 3, 3)), List.of(), new Span("a.md", 3, 6));
    Table bottom =
        new Table(
            new Row(List.of(), new Span("a.md", 13, 13)), List.of(), new Span("a.md", 13, 16));

    assertThat(
            new OneSourceRecommender()
                .recommend(
                    new FakeSpecTree(
                        graph.build(),
                        Map.of(
                            "a.md",
                            new DocumentTree("a.md", Optional.empty(), List.of(top, bottom)))),
                    List.of()))
        .isEmpty();
  }

  @Test
  void countColumnOfOneRowWithoutThatCellOrWithOneWordInsteadOfOneNumberIsAdvisedNothing() {
    TestGraphBuilder graph =
        new TestGraphBuilder()
            .document("index.md", 6)
            .document("a.md", 60)
            .document("b.md", 60)
            .numbered("a.md", "R", NodeKind.REQUIREMENT, 19, 3)
            .written("index.md", 3, EdgeKind.LINKS, "a.md", "a.md")
            .written("index.md", 4, EdgeKind.LINKS, "b.md", "b.md");
    Span line = new Span("index.md", 1, 1);
    Table table =
        new Table(
            new Row(
                List.of(
                    new Cell(List.of(new Text("Part", line)), line),
                    new Cell(List.of(new Text("Requirements", line)), line)),
                line),
            List.of(
                new Row(
                    List.of(new Cell(List.of(new Text("a", new Span("index.md", 3, 3))), line)),
                    new Span("index.md", 3, 3)),
                new Row(
                    List.of(
                        new Cell(List.of(new Text("b", new Span("index.md", 4, 4))), line),
                        new Cell(List.of(new Text("many", new Span("index.md", 4, 4))), line)),
                    new Span("index.md", 4, 4))),
            new Span("index.md", 1, 4));

    assertThat(
            new OneSourceRecommender()
                .recommend(
                    new FakeSpecTree(
                        graph.build(),
                        Map.of(
                            "index.md",
                            new DocumentTree("index.md", Optional.empty(), List.of(table)))),
                    List.of()))
        .isEmpty();
  }

  @Test
  void termDefinedInTwoFilesIsAdvisedTheFileHoldingMostEvenWhenItSortsLast() {
    TestGraphBuilder graph =
        new TestGraphBuilder()
            .node("zeta.md", "term:Session", NodeKind.TERM, 2, 2)
            .node("zeta.md", "term:Token", NodeKind.TERM, 3, 3)
            .node("alpha.md", "term:session", NodeKind.TERM, 4, 4);

    assertThat(
            new OneSourceRecommender()
                .recommend(new FakeSpecTree(graph.build(), Map.of()), List.of()))
        .extracting(Recommendation::change)
        .containsExactly("define `session` once, in `zeta.md`, and link it from `alpha.md`");
  }

  @Test
  void sectionNamedLikeOneTermIsNotCountedAsItsSecondDefinition() {
    TestGraphBuilder graph =
        new TestGraphBuilder()
            .node("glossary.md", "term:Session", NodeKind.TERM, 2, 2)
            .node("specs/auth.md", "session", NodeKind.SECTION, 4, 4);

    assertThat(
            new OneSourceRecommender()
                .recommend(new FakeSpecTree(graph.build(), Map.of()), List.of()))
        .isEmpty();
  }
}
