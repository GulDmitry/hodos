package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.model.Finding;
import dev.hodos.core.tree.Cell;
import dev.hodos.core.tree.Code;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Heading;
import dev.hodos.core.tree.Link;
import dev.hodos.core.tree.ListItem;
import dev.hodos.core.tree.Passage;
import dev.hodos.core.tree.Row;
import dev.hodos.core.tree.Table;
import dev.hodos.core.tree.Text;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class CitedLinesGateTest {

  private final CitedLinesGate gate = new CitedLinesGate(List.of("java", "md"));

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "The check lives in src/Main.java:12 today. | src/Main.java:12",
        "See Gate.java#L40 for it. | Gate.java#L40",
        "The rule is on line 12 of Main.java today. | line 12 of Main.java",
        "The rule sits in src/Main.java, line 12. | src/Main.java, line 12",
        "Gate.java lines 3 to 5 hold it. | Gate.java lines 3"
      })
  void proseCitingSourceFileByLineNamesPageLineAndCitation(String prose, String citation) {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder().document("docs/a.md", "intro").build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT),
            Map.of(
                "docs/a.md",
                new DocumentTree(
                    "docs/a.md",
                    Optional.empty(),
                    List.of(
                        new Passage(
                            List.of(new Text(prose, new Span("docs/a.md", 6, 6))),
                            new Span("docs/a.md", 6, 6))))),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "lines",
                "docs/a.md",
                6,
                "citation `" + citation + "` names a line, which the next edit moves"));
  }

  @Test
  void lineNumberTiedToNoFileNameGivesNothing() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder().document("docs/a.md").build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT),
            Map.of(
                "docs/a.md",
                new DocumentTree(
                    "docs/a.md",
                    Optional.empty(),
                    List.of(
                        new Passage(
                            List.of(
                                new Text(
                                    "The parser keeps body line 2.", new Span("docs/a.md", 2, 2)),
                                new Text(
                                    " The rule is on line 7 of the page.",
                                    new Span("docs/a.md", 3, 3)),
                                new Text(" Lines 3 to 5 hold it.", new Span("docs/a.md", 4, 4))),
                            new Span("docs/a.md", 2, 4))))),
            Map.of());

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(strings = {"src/Main.java:12", "line 7 of Main.java"})
  void citationWrittenAsCodeGivesNothing(String code) {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder().document("docs/a.md").build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT),
            Map.of(
                "docs/a.md",
                new DocumentTree(
                    "docs/a.md",
                    Optional.empty(),
                    List.of(
                        new Passage(
                            List.of(
                                new Text("Run ", new Span("docs/a.md", 2, 2)),
                                new Code(code, new Span("docs/a.md", 2, 2)),
                                new Text(
                                    " at the first line, in example.com:8080.",
                                    new Span("docs/a.md", 2, 2))),
                            new Span("docs/a.md", 2, 2))))),
            Map.of());

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void citationInHeadingListItemTableCellOrLinkTextIsNamed() {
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
                        new Heading(
                            1,
                            List.of(new Text("On Main.java line 1", new Span("a.md", 1, 1))),
                            new Span("a.md", 1, 1)),
                        new ListItem(
                            List.of(
                                new Passage(
                                    List.of(
                                        new Link(
                                            "b.md",
                                            List.of(
                                                new Text(
                                                    "see line 2 of Gate.java",
                                                    new Span("a.md", 2, 2))),
                                            new Span("a.md", 2, 2))),
                                    new Span("a.md", 2, 2))),
                            new Span("a.md", 2, 2)),
                        new Table(
                            new Row(
                                List.of(
                                    new Cell(
                                        List.of(new Text("Id", new Span("a.md", 3, 3))),
                                        new Span("a.md", 3, 3))),
                                new Span("a.md", 3, 3)),
                            List.of(
                                new Row(
                                    List.of(
                                        new Cell(
                                            List.of(
                                                new Text("at Main.java:5", new Span("a.md", 5, 5))),
                                            new Span("a.md", 5, 5))),
                                    new Span("a.md", 5, 5))),
                            new Span("a.md", 3, 5))))),
            Map.of());

    assertThat(gate.run(tree).findings()).extracting(Finding::line).containsExactly(1, 2, 5);
  }

  @Test
  void theGateIsNamedLines() {
    assertThat(gate.id()).isEqualTo("lines");
  }

  @Test
  void whenExtensionIsNotGivenThenItsCitationIsNoFinding() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder().document("docs/a.md", "intro").build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT),
            Map.of(
                "docs/a.md",
                new DocumentTree(
                    "docs/a.md",
                    Optional.empty(),
                    List.of(
                        new Passage(
                            List.of(
                                new Text(
                                    "The check lives in src/Main.java:12 today.",
                                    new Span("docs/a.md", 6, 6))),
                            new Span("docs/a.md", 6, 6))))),
            Map.of());

    assertThat(new CitedLinesGate(List.of("md")).run(tree).findings()).isEmpty();
  }
}
