package dev.hodos.adapter.profile.node;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.adapter.markdown.DocumentTreeBuilder;
import dev.hodos.adapter.profile.load.ProfileLoader;
import dev.hodos.adapter.profile.role.FileRole;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.tree.Cell;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Row;
import dev.hodos.core.tree.Table;
import dev.hodos.core.tree.Text;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class NodeRulesTest {

  @TempDir private Path root;

  @Test
  void rowWhoseIdColumnMatchesGivesOneNodeWithItsSpanAndFields() throws IOException {
    Path profile = root.resolve("profile.yml");
    Files.writeString(
        profile,
        "{profile: acme, version: 1, schema: hodos-profile/1,"
            + " files: [{id: part, glob: '*/*.md'}, {id: delta, glob: '*/deltas/*.md'}],"
            + " ignore: [{block: fenced}], nodes: ["
            + "{kind: requirement, in: part, select: table-row,"
            + " id: {column: Id, pattern: '^R\\d+$'}, fields: {summary: {column: 2}}}]}");

    assertThat(
            new NodeRules(new ProfileLoader().load(profile))
                .nodes(
                    new DocumentTreeBuilder()
                        .read(
                            "billing/03-rules.md",
                            """
                            # Rules

                            | Id | Rule |
                            |----|------|
                            | R12 | A refund is paid once |
                            """),
                    new FileRole("part", new TreeMap<>())))
        .containsExactly(
            new Node(
                CanonicalId.declared("billing/03-rules.md", "R12"),
                NodeKind.REQUIREMENT,
                "spec",
                new Span("billing/03-rules.md", 5, 5),
                new TreeMap<>(
                    Map.of(
                        "Id",
                        "R12",
                        "Rule",
                        "A refund is paid once",
                        "summary",
                        "A refund is paid once"))));
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      quoteCharacter = '"',
      textBlock =
          """
          "table-row, id: {pattern: '^R\\d+$'}"                    | part  | "| Id | Rule |\\n|----|------|\\n| n/a | A refund is paid once |\\n"
          "table-row, id: {column: 1}"                            | part  | "| Id |\\n|----|\\n|  |\\n"
          "table-row, id: {pattern: '^R\\d+$'}"                    | delta | "| Id | Rule |\\n|----|------|\\n| R12 | A refund is paid once |\\n"
          "heading, pattern: '^(?P<id>\\d*)\\s*(?P<title>.+)$'" | part  | "## Notes\\n"
          "heading"                                               | part  | "## !!!\\n"
          """)
  void structureWhoseIdDoesNotMatchOrIsEmptyOrHasAnotherRoleGivesNoNode(
      String select, String role, String text) throws IOException {
    Path profile = root.resolve("profile.yml");
    Files.writeString(
        profile,
        "{profile: acme, version: 1, schema: hodos-profile/1,"
            + " files: [{id: part, glob: '*/*.md'}, {id: delta, glob: '*/deltas/*.md'}],"
            + " ignore: [{block: fenced}], nodes: [{kind: requirement, in: part, select: "
            + select
            + "}]}");

    assertThat(
            new NodeRules(new ProfileLoader().load(profile))
                .nodes(
                    new DocumentTreeBuilder()
                        .read("billing/03-rules.md", text.replace("\\n", "\n")),
                    new FileRole(role, new TreeMap<>())))
        .isEmpty();
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      textBlock =
          """
          [Id, 1]
          [Key, 3]
          [4, Id]
          Id
          """)
  void columnNamedByHeaderIsReadFromTheThirdCell(String column) throws IOException {
    Path profile = root.resolve("profile.yml");
    Files.writeString(
        profile,
        "{profile: acme, version: 1, schema: hodos-profile/1,"
            + " files: [{id: part, glob: '*/*.md'}, {id: delta, glob: '*/deltas/*.md'}],"
            + " ignore: [{block: fenced}], nodes: ["
            + "{kind: requirement, in: part, select: table-row, id: {column: "
            + column
            + "}}]}");

    assertThat(
            new NodeRules(new ProfileLoader().load(profile))
                .nodes(
                    new DocumentTreeBuilder()
                        .read(
                            "billing/03-rules.md",
                            "| Rule | Owner | Id |\n|---|---|---|\n| Paid once | billing | R7 |\n"),
                    new FileRole("part", new TreeMap<>())))
        .extracting(Node::id)
        .containsExactly(CanonicalId.declared("billing/03-rules.md", "R7"));
  }

  @Test
  void headingMatchingPatternCarriesIdAndTitle() throws IOException {
    Path profile = root.resolve("profile.yml");
    Files.writeString(
        profile,
        "{profile: acme, version: 1, schema: hodos-profile/1,"
            + " files: [{id: part, glob: '*/*.md'}, {id: delta, glob: '*/deltas/*.md'}],"
            + " ignore: [{block: fenced}], nodes: ["
            + "{kind: section, in: part, select: heading, levels: [2, 3],"
            + " pattern: '^(?P<id>\\d+(?:\\.\\d+)?)\\.?\\s+(?P<title>.+)$'}]}");

    assertThat(
            new NodeRules(new ProfileLoader().load(profile))
                .nodes(
                    new DocumentTreeBuilder()
                        .read(
                            "billing/02-orders.md",
                            """
                            # 1 Billing

                            ## 2. Orders

                            text

                            ### 2.1 Refunds

                            more

                            ## Notes

                            ## 3. Returns
                            """),
                    new FileRole("part", new TreeMap<>())))
        .containsExactly(
            new Node(
                CanonicalId.declared("billing/02-orders.md", "2"),
                NodeKind.SECTION,
                "spec",
                new Span("billing/02-orders.md", 3, 9),
                new TreeMap<>(Map.of("path", "1 Billing > 2. Orders", "title", "Orders"))),
            new Node(
                CanonicalId.declared("billing/02-orders.md", "2.1"),
                NodeKind.SECTION,
                "spec",
                new Span("billing/02-orders.md", 7, 9),
                new TreeMap<>(
                    Map.of("path", "1 Billing > 2. Orders > 2.1 Refunds", "title", "Refunds"))),
            new Node(
                CanonicalId.declared("billing/02-orders.md", "3"),
                NodeKind.SECTION,
                "spec",
                new Span("billing/02-orders.md", 13, 13),
                new TreeMap<>(Map.of("path", "1 Billing > 3. Returns", "title", "Returns"))));
  }

  @Test
  void headingWithoutPatternIsSluggedByItsTitleUnderItsHeading() throws IOException {
    Path profile = root.resolve("profile.yml");
    Files.writeString(
        profile,
        "{profile: acme, version: 1, schema: hodos-profile/1,"
            + " files: [{id: part, glob: '*/*.md'}, {id: delta, glob: '*/deltas/*.md'}],"
            + " ignore: [{block: fenced}], nodes: ["
            + "{kind: requirement, in: part, select: heading, under-heading: Requirements}]}");

    assertThat(
            new NodeRules(new ProfileLoader().load(profile))
                .nodes(
                    new DocumentTreeBuilder()
                        .read(
                            "specs/check/spec.md",
                            """
                            # check

                            ## Purpose

                            ### Not one

                            ## Requirements

                            ### Requirement: A link reaches a file

                            ## Other

                            ### Requirement: Stray
                            """),
                    new FileRole("part", new TreeMap<>())))
        .containsExactly(
            new Node(
                CanonicalId.declared("specs/check/spec.md", "requirement-a-link-reaches-a-file"),
                NodeKind.REQUIREMENT,
                "spec",
                new Span("specs/check/spec.md", 9, 9),
                new TreeMap<>(
                    Map.of(
                        "path",
                        "check > Requirements > Requirement: A link reaches a file",
                        "title",
                        "Requirement: A link reaches a file"))));
  }

  @Test
  void fieldTableUnderMatchingHeadingGivesOneNodeWithEachFieldSpanningItsSection()
      throws IOException {
    Path profile = root.resolve("profile.yml");
    Files.writeString(
        profile,
        "{profile: acme, version: 1, schema: hodos-profile/1,"
            + " files: [{id: part, glob: '*/*.md'}, {id: delta, glob: '*/deltas/*.md'}],"
            + " ignore: [{block: fenced}], nodes: ["
            + "{kind: decision, in: part, select: field-table,"
            + " id: {heading-pattern: '^(?P<id>D\\d+)\\b'}}]}");

    assertThat(
            new NodeRules(new ProfileLoader().load(profile))
                .nodes(
                    new DocumentTreeBuilder()
                        .read(
                            "billing/05-decisions.md",
                            """
                            ## D7 Refund in full

                            Accepted.

                            | Field | Value |
                            |---|---|
                            | Supersedes | D3 |
                            | Applied in | §2.1 |

                            The refund follows the order.

                            ### Context

                            Card payments only.

                            ## Notes

                            | Field | Value |
                            |---|---|
                            | Owner | billing |
                            """),
                    new FileRole("part", new TreeMap<>())))
        .containsExactly(
            new Node(
                CanonicalId.declared("billing/05-decisions.md", "D7"),
                NodeKind.DECISION,
                "spec",
                new Span("billing/05-decisions.md", 1, 14),
                new TreeMap<>(Map.of("Supersedes", "D3", "Applied in", "§2.1"))));
  }

  @Test
  void frontMatterGivesOneNodeIdentifiedByItsKeyWithEveryKeyAsField() throws IOException {
    Path profile = root.resolve("profile.yml");
    Files.writeString(
        profile,
        "{profile: acme, version: 1, schema: hodos-profile/1,"
            + " files: [{id: part, glob: '*/*.md'}, {id: delta, glob: '*/deltas/*.md'}],"
            + " ignore: [{block: fenced}], nodes: ["
            + "{kind: decision, in: part, select: front-matter,"
            + " id: {column: id, pattern: '^D\\d+$'}}]}");

    assertThat(
            new NodeRules(new ProfileLoader().load(profile))
                .nodes(
                    new DocumentTreeBuilder()
                        .read(
                            "billing/d4.md",
                            "---\nid: D4\ntags:\n  - billing\n  - orders\n---\n# Refunds\n"),
                    new FileRole("part", new TreeMap<>())))
        .containsExactly(
            new Node(
                CanonicalId.declared("billing/d4.md", "D4"),
                NodeKind.DECISION,
                "spec",
                new Span("billing/d4.md", 1, 6),
                new TreeMap<>(Map.of("id", "D4", "tags", "billing, orders"))));
  }

  @Test
  void listItemMatchingPatternGivesNodeAndOtherItemsGiveNone() throws IOException {
    Path profile = root.resolve("profile.yml");
    Files.writeString(
        profile,
        "{profile: acme, version: 1, schema: hodos-profile/1,"
            + " files: [{id: part, glob: '*/*.md'}, {id: delta, glob: '*/deltas/*.md'}],"
            + " ignore: [{block: fenced}], nodes: ["
            + "{kind: test, in: part, select: list-item, under-heading: Tests,"
            + " pattern: '^(?P<id>T\\d+):\\s+(?P<title>.+)$'}]}");

    assertThat(
            new NodeRules(new ProfileLoader().load(profile))
                .nodes(
                    new DocumentTreeBuilder()
                        .read(
                            "billing/07-tests.md",
                            """
                            # Tests

                            - T1: a refund is paid
                              - T2: once
                            - a note

                            # Notes

                            - T3: stray
                            """),
                    new FileRole("part", new TreeMap<>())))
        .extracting(Node::id, Node::fields)
        .containsExactly(
            tuple(
                CanonicalId.declared("billing/07-tests.md", "T1"),
                Map.of("title", "a refund is paid")),
            tuple(CanonicalId.declared("billing/07-tests.md", "T2"), Map.of("title", "once")));
  }

  @Test
  void rowShorterThanItsHeaderGivesNoNodeForItsMissingIdCell() throws IOException {
    Path profile = root.resolve("profile.yml");
    Files.writeString(
        profile,
        "{profile: acme, version: 1, schema: hodos-profile/1,"
            + " files: [{id: part, glob: '*/*.md'}, {id: delta, glob: '*/deltas/*.md'}],"
            + " ignore: [{block: fenced}], nodes: ["
            + "{kind: requirement, in: part, select: table-row, id: {column: [Owner, 1]},"
            + " fields: {owner: {column: Owner}}}]}");
    Span span = new Span("billing/03-rules.md", 1, 1);

    assertThat(
            new NodeRules(new ProfileLoader().load(profile))
                .nodes(
                    new DocumentTree(
                        "billing/03-rules.md",
                        Optional.empty(),
                        List.of(
                            new Table(
                                new Row(
                                    List.of(
                                        new Cell(List.of(new Text("Id", span)), span),
                                        new Cell(List.of(new Text("Owner", span)), span)),
                                    span),
                                List.of(
                                    new Row(
                                        List.of(new Cell(List.of(new Text("R7", span)), span)),
                                        span)),
                                span))),
                    new FileRole("part", new TreeMap<>())))
        .isEmpty();
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      quoteCharacter = '"',
      textBlock =
          """
          ""                                 | 1
          "ignore: [{glob: '**/archive/**'}], " | 1
          "ignore: [{block: fenced}], "         | 0
          """)
  void fencedBlockGivesNodeByItsInfoUnlessAnIgnoreRuleDropsFencedBlocks(String ignore, int count)
      throws IOException {
    Path profile = root.resolve("profile.yml");
    Files.writeString(
        profile,
        "{profile: acme, version: 1, schema: hodos-profile/1, files: [{id: part, glob: '*.md'}], "
            + ignore
            + "nodes: [{kind: rule, in: part, select: fenced-block,"
            + " pattern: '^rule\\s+(?P<id>[\\w-]+)$'}]}");

    assertThat(
            new NodeRules(new ProfileLoader().load(profile))
                .nodes(
                    new DocumentTreeBuilder()
                        .read(
                            "rules.md",
                            "A rule:\n\n```rule paid-once\nonce\n```\n\n```text\nx\n```\n"),
                    new FileRole("part", new TreeMap<>())))
        .hasSize(count);
  }
}
