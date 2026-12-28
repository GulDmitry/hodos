package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class DuplicatesGateTest {

  private final DuplicatesGate gate = new DuplicatesGate();

  @Test
  void requirementsDifferingOnlyInCaseSpacingAndPunctuationGiveOneFindingNamingBoth() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("links#requirement:a-link-reaches-a-file"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/links/spec.md", 3, 7),
                    Map.of("title", "A link reaches a file"))
                .node(
                    new CanonicalId("links#requirement:a-link-reaches-a-file/a-broken-link"),
                    NodeKind.SCENARIO,
                    new Span("specs/links/spec.md", 6, 7))
                .node(
                    new CanonicalId("pages#requirement:every-link-resolves"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/pages/spec.md", 3, 7),
                    Map.of("title", "a LINK reaches a file!"))
                .node(
                    new CanonicalId("pages#requirement:a-page-is-short"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/pages/spec.md", 8, 9),
                    Map.of("title", "A page is short"))
                .build(),
            Set.of(),
            Set.of(NodeKind.REQUIREMENT, NodeKind.SCENARIO),
            Map.of(
                "specs/links/spec.md",
                new TestDocumentBuilder("specs/links/spec.md")
                    .frontMatter(3, "owner", "links")
                    .heading(3, 3, "Requirement: A link reaches a file")
                    .passage(4, "Every relative link SHALL reach a file. `hodos check` reports it.")
                    .fenced(5, "links.md")
                    .passage(7, "A broken link is named.")
                    .build(),
                "specs/pages/spec.md",
                new TestDocumentBuilder("specs/pages/spec.md")
                    .heading(3, 3, "Requirement: a LINK reaches a file!")
                    .item(4, "`hodos  check` REPORTS it!")
                    .table(5, "", "[every relative link, shall reach a](x.md) | FILE")
                    .passage(9, "A page stays short.")
                    .table(10, "", "An unrelated row.")
                    .build()),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "duplicates",
                "specs/links/spec.md",
                3,
                "requirements `links#requirement:a-link-reaches-a-file`,"
                    + " `pages#requirement:every-link-resolves` state the same clauses"));
  }

  @Test
  void twoRequirementsOfOneCapabilitySharingTitleGiveOneFinding() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("links#requirement:r1"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/links/spec.md", 3, 3),
                    Map.of("title", "A link reaches a file"))
                .node(
                    new CanonicalId("links#requirement:r2"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/links/spec.md", 9, 9),
                    Map.of("title", "A link reaches a FILE."))
                .node(
                    new CanonicalId("links#requirement:r1/a-link-reaches-a-file"),
                    NodeKind.SCENARIO,
                    new Span("specs/links/spec.md", 5, 5),
                    Map.of("title", "A link reaches a file"))
                .node(
                    new CanonicalId("links#requirement:r3"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/links/spec.md", 12, 12))
                .node(
                    new CanonicalId("links#requirement:r4"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/links/spec.md", 14, 14))
                .build(),
            Set.of(),
            Set.of(NodeKind.REQUIREMENT, NodeKind.SCENARIO),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "duplicates",
                "specs/links/spec.md",
                3,
                "requirements `links#requirement:r1`, `links#requirement:r2` of `links` share the"
                    + " title `A link reaches a file`"));
  }

  @Test
  void sameTitleInTwoCapabilitiesWithOtherTextGivesNothing() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("links#requirement:a-link-reaches-a-file"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/links/spec.md", 3, 4),
                    Map.of("title", "A link reaches a file"))
                .node(
                    new CanonicalId("pages#requirement:a-link-reaches-a-file"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/pages/spec.md", 3, 4),
                    Map.of("title", "A link reaches a file"))
                .node(
                    new CanonicalId("index#requirement:a-link-reaches-a-file"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/index/spec.md", 3, 4),
                    Map.of("title", "A link reaches a file"))
                .node(
                    new CanonicalId("check#requirement:a-link-reaches-a-file"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/check/spec.md", 3, 4),
                    Map.of("title", "A link reaches a file"))
                .build(),
            Set.of(),
            Set.of(NodeKind.REQUIREMENT, NodeKind.SCENARIO),
            Map.of(
                "specs/links/spec.md",
                new TestDocumentBuilder("specs/links/spec.md")
                    .passage(4, "Every link SHALL reach a file.")
                    .build(),
                "specs/pages/spec.md",
                new TestDocumentBuilder("specs/pages/spec.md")
                    .passage(4, "Every page SHALL be linked.")
                    .build()),
            Map.of());

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void theGateIsNamedDuplicates() {
    assertThat(gate.id()).isEqualTo("duplicates");
  }

  @Test
  void tableRowsStatingOneRuleUnderTheirOwnIdsAndTitlesGiveOneFinding() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("billing#requirement:R1"),
                    NodeKind.REQUIREMENT,
                    new Span("billing/rules.md", 3, 3),
                    Map.of("title", "Invoices"))
                .node(
                    new CanonicalId("shipping#requirement:R7"),
                    NodeKind.REQUIREMENT,
                    new Span("shipping/rules.md", 3, 3),
                    Map.of("title", "Bills"))
                .build(),
            Set.of(),
            Set.of(NodeKind.REQUIREMENT),
            Map.of(
                "billing/rules.md",
                new TestDocumentBuilder("billing/rules.md")
                    .table(
                        1, "Id | Title | Rule", "R1 | Invoices | An invoice SHALL name its order.")
                    .build(),
                "shipping/rules.md",
                new TestDocumentBuilder("shipping/rules.md")
                    .table(1, "Id | Title | Rule", "R7 | Bills | an invoice shall name its order")
                    .build()),
            Map.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "duplicates",
                "billing/rules.md",
                3,
                "requirements `billing#requirement:R1`, `shipping#requirement:R7` state the same"
                    + " clauses"));
  }

  @Test
  void requirementsSharingOnlyTheirLeadUnderOtherTitlesAndScenariosGiveNothing() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("fork#requirement:fork-outputs-json"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/fork/spec.md", 1, 4),
                    Map.of("title", "Fork outputs JSON"))
                .node(
                    new CanonicalId("fork#requirement:fork-outputs-json/success"),
                    NodeKind.SCENARIO,
                    new Span("specs/fork/spec.md", 3, 4))
                .node(
                    new CanonicalId("init#requirement:init-outputs-json"),
                    NodeKind.REQUIREMENT,
                    new Span("specs/init/spec.md", 1, 4),
                    Map.of("title", "Init outputs JSON"))
                .node(
                    new CanonicalId("init#requirement:init-outputs-json/success"),
                    NodeKind.SCENARIO,
                    new Span("specs/init/spec.md", 3, 4))
                .build(),
            Set.of(),
            Set.of(NodeKind.REQUIREMENT, NodeKind.SCENARIO),
            Map.of(
                "specs/fork/spec.md",
                new TestDocumentBuilder("specs/fork/spec.md")
                    .heading(1, 3, "Requirement: Fork outputs JSON")
                    .passage(2, "The CLI SHALL support `--json` for machine-readable output.")
                    .item(4, "**THEN** the output holds `forked` and `source`")
                    .build(),
                "specs/init/spec.md",
                new TestDocumentBuilder("specs/init/spec.md")
                    .heading(1, 3, "Requirement: Init outputs JSON")
                    .passage(2, "The CLI SHALL support `--json` for machine-readable output.")
                    .item(4, "**THEN** the output holds `created` and `path`")
                    .build()),
            Map.of());

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void templatedRequirementInTwoCapabilitiesIsStillReportedTwice() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .node(
                    new CanonicalId("business/a/cart#requirement:list-orders"),
                    NodeKind.REQUIREMENT,
                    new Span("business/a/cart/spec.md", 3, 5),
                    Map.of("title", "List orders"))
                .node(
                    new CanonicalId("business/b/pay#requirement:list-orders"),
                    NodeKind.REQUIREMENT,
                    new Span("business/b/pay/spec.md", 3, 5),
                    Map.of("title", "List orders"))
                .build(),
            Set.of(),
            Set.of(NodeKind.REQUIREMENT),
            Map.of(
                "business/a/cart/spec.md",
                new TestDocumentBuilder("business/a/cart/spec.md")
                    .heading(3, 3, "Requirement: List orders")
                    .passage(4, "The system SHALL list the orders.")
                    .build(),
                "business/b/pay/spec.md",
                new TestDocumentBuilder("business/b/pay/spec.md")
                    .heading(3, 3, "Requirement: List orders")
                    .passage(4, "The system SHALL list the orders.")
                    .build()),
            Map.of());

    assertThat(gate.run(tree).findings())
        .extracting(Finding::message)
        .allSatisfy(message -> assertThat(message).contains("business/a/cart", "business/b/pay"));
    assertThat(gate.run(tree).findings()).isNotEmpty();
  }
}
