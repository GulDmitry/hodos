package dev.hodos.adapter.markdown;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Span;
import dev.hodos.core.tree.Cell;
import dev.hodos.core.tree.Code;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.FencedBlock;
import dev.hodos.core.tree.FrontMatter;
import dev.hodos.core.tree.Header;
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
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class DocumentTreeBuilderTest {

  private final DocumentTreeBuilder builder = new DocumentTreeBuilder();

  @Test
  void frontMatterIsOneBlockHoldingEachKeyWithItsValuesAndLines() {
    DocumentTree tree =
        builder.read(
            "decisions/d4.md",
            """
            ---
            id: D4
            tags:
              - billing
              - orders
            ---
            # Refunds
            """);

    assertThat(tree.blocks().getFirst())
        .isEqualTo(
            new FrontMatter(
                new TreeMap<>(Map.of("id", List.of("D4"), "tags", List.of("billing", "orders"))),
                new Span("decisions/d4.md", 1, 6)));
  }

  @Test
  void aCommentHeaderNumberedHeadingsAndTableRowsEachHoldTheirLines() {
    DocumentTree tree =
        builder.read(
            "orders/02-orders.md",
            """
            <!-- part: orders -->
            ## 2. Orders

            ### 2.1 Refunds

            | Id | Rule |
            |----|------|
            | R1 | A refund names its order |
            | R2 | A refund is paid once |
            """);

    assertThat(tree)
        .isEqualTo(
            new DocumentTree(
                "orders/02-orders.md",
                Optional.of(
                    new Header("<!-- part: orders -->", new Span("orders/02-orders.md", 1, 1))),
                List.of(
                    new Heading(
                        2,
                        List.of(new Text("2. Orders", new Span("orders/02-orders.md", 2, 2))),
                        new Span("orders/02-orders.md", 2, 2)),
                    new Heading(
                        3,
                        List.of(new Text("2.1 Refunds", new Span("orders/02-orders.md", 4, 4))),
                        new Span("orders/02-orders.md", 4, 4)),
                    new Table(
                        new Row(
                            List.of(
                                new Cell(
                                    List.of(new Text("Id", new Span("orders/02-orders.md", 6, 6))),
                                    new Span("orders/02-orders.md", 6, 6)),
                                new Cell(
                                    List.of(
                                        new Text("Rule", new Span("orders/02-orders.md", 6, 6))),
                                    new Span("orders/02-orders.md", 6, 6))),
                            new Span("orders/02-orders.md", 6, 6)),
                        List.of(
                            new Row(
                                List.of(
                                    new Cell(
                                        List.of(
                                            new Text("R1", new Span("orders/02-orders.md", 8, 8))),
                                        new Span("orders/02-orders.md", 8, 8)),
                                    new Cell(
                                        List.of(
                                            new Text(
                                                "A refund names its order",
                                                new Span("orders/02-orders.md", 8, 8))),
                                        new Span("orders/02-orders.md", 8, 8))),
                                new Span("orders/02-orders.md", 8, 8)),
                            new Row(
                                List.of(
                                    new Cell(
                                        List.of(
                                            new Text("R2", new Span("orders/02-orders.md", 9, 9))),
                                        new Span("orders/02-orders.md", 9, 9)),
                                    new Cell(
                                        List.of(
                                            new Text(
                                                "A refund is paid once",
                                                new Span("orders/02-orders.md", 9, 9))),
                                        new Span("orders/02-orders.md", 9, 9))),
                                new Span("orders/02-orders.md", 9, 9))),
                        new Span("orders/02-orders.md", 6, 9)))));
  }

  @Test
  void aCommentBelowTheFirstLineIsNoHeader() {
    DocumentTree tree =
        builder.read(
            "orders/02-orders.md",
            """

            <!-- part: orders -->
            """);

    assertThat(tree.header()).isEmpty();
  }

  @Test
  void aHardLineBreakEndsItsLineAsAnHtmlBreakDoes() {
    DocumentTree tree =
        builder.read(
            "rules.md",
            """
            A refund names\\
            its order
            """);

    assertThat(tree.blocks())
        .containsExactly(
            new Passage(
                List.of(
                    new Text("A refund names", new Span("rules.md", 1, 1)),
                    new Text(Text.LINE_END, new Span("rules.md", 1, 1)),
                    new Text("its order", new Span("rules.md", 2, 2))),
                new Span("rules.md", 1, 2)));
  }

  @Test
  void anHtmlBreakEndsItsLineAndOtherInlineHtmlGivesNoText() {
    DocumentTree tree =
        builder.read(
            "rules.md",
            """
            A refund<BR/> names <b>its</b> order<br>
            """);

    assertThat(tree.blocks())
        .containsExactly(
            new Passage(
                List.of(
                    new Text("A refund", new Span("rules.md", 1, 1)),
                    new Text(Text.LINE_END, new Span("rules.md", 1, 1)),
                    new Text(" names ", new Span("rules.md", 1, 1)),
                    new Text("its", new Span("rules.md", 1, 1)),
                    new Text(" order", new Span("rules.md", 1, 1)),
                    new Text(Text.LINE_END, new Span("rules.md", 1, 1))),
                new Span("rules.md", 1, 1)));
  }

  @Test
  void aCellKeepsItsInlineCodeAndItsLinkWithTheirSpans() {
    DocumentTree tree =
        builder.read(
            "api.md",
            """
            | Call | Rule |
            |------|------|
            | `PUT /orders` | [the rule](rules.md#r3) |
            """);

    assertThat(tree.blocks())
        .containsExactly(
            new Table(
                new Row(
                    List.of(
                        new Cell(
                            List.of(new Text("Call", new Span("api.md", 1, 1))),
                            new Span("api.md", 1, 1)),
                        new Cell(
                            List.of(new Text("Rule", new Span("api.md", 1, 1))),
                            new Span("api.md", 1, 1))),
                    new Span("api.md", 1, 1)),
                List.of(
                    new Row(
                        List.of(
                            new Cell(
                                List.of(new Code("PUT /orders", new Span("api.md", 3, 3))),
                                new Span("api.md", 3, 3)),
                            new Cell(
                                List.of(
                                    new Link(
                                        "rules.md#r3",
                                        List.of(new Text("the rule", new Span("api.md", 3, 3))),
                                        new Span("api.md", 3, 3))),
                                new Span("api.md", 3, 3))),
                        new Span("api.md", 3, 3))),
                new Span("api.md", 1, 3)));
  }

  @Test
  void aPipeTableInsideFencedBlockIsOneFencedBlockAndNoTable() {
    DocumentTree tree =
        builder.read(
            "rules.md",
            """
            ```text
            | Id | Rule |
            |----|------|
            | R1 | A refund names its order |
            ```
            """);

    assertThat(tree.blocks())
        .containsExactly(
            new FencedBlock(
                "text",
                """
                | Id | Rule |
                |----|------|
                | R1 | A refund names its order |
                """,
                new Span("rules.md", 1, 5)));
  }

  @Test
  void aListItemHoldsEveryLineOfItsText() {
    DocumentTree tree =
        builder.read(
            "rules.md",
            """
            - A refund names
              its order
            """);

    assertThat(tree.blocks())
        .containsExactly(
            new ListItem(
                List.of(
                    new Passage(
                        List.of(
                            new Text("A refund names", new Span("rules.md", 1, 1)),
                            new Text("\n", new Span("rules.md", 1, 2)),
                            new Text("its order", new Span("rules.md", 2, 2))),
                        new Span("rules.md", 1, 2))),
                new Span("rules.md", 1, 2)));
  }
}
