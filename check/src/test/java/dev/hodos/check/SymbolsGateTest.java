package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class SymbolsGateTest {

  private final SymbolsGate gate = new SymbolsGate();

  @Test
  void classNoSourceRootHoldsNamesRequirementAndSymbol() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("specs/check/spec.md")
                .edge(
                    new Edge(
                        new CanonicalId("check#requirement:links"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("#code:LinksGate"),
                        new Span("specs/check/spec.md", 6, 6),
                        "LinksGate",
                        "LinksGate",
                        false,
                        new TreeMap<>()))
                .edge(
                    new Edge(
                        new CanonicalId("check#requirement:links"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("#code:Gate"),
                        new Span("specs/check/spec.md", 6, 6),
                        "Gate",
                        "Gate"))
                .edge(
                    new Edge(
                        new CanonicalId("check#requirement:links"),
                        EdgeKind.MENTIONS,
                        new CanonicalId("check#term:fee"),
                        new Span("specs/check/spec.md", 7, 7),
                        "fee",
                        "fee",
                        false,
                        new TreeMap<>()))
                .build(),
            Set.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "symbols",
                "specs/check/spec.md",
                6,
                "symbol `LinksGate` of `check#requirement:links` is declared in no source root"));
  }

  @Test
  void unparsedCodeFileGivesOneNoticeAndNoFinding() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("src/Bad.php")
                .diagnostic("unparsed-source", "src/Bad.php", new Span("src/Bad.php", 2, 2))
                .build(),
            Set.of(),
            Set.of(NodeKind.CODE_SYMBOL),
            Map.of(),
            Map.of());

    GateResult result = gate.run(tree);

    assertThat(result.findings()).isEmpty();
    assertThat(result.notices()).containsExactly("unparsed-source: src/Bad.php:2 does not parse");
  }

  @Test
  void governsGlobMatchingNoFileNamesCapabilityAndGlob() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("specs/check/spec.md")
                .edge(
                    new Edge(
                        new CanonicalId("check#capability:check"),
                        EdgeKind.GOVERNS,
                        new CanonicalId("#glob:check/src/**"),
                        new Span("specs/check/spec.md", 1, 1),
                        "check/src/**",
                        "check/src/**"))
                .edge(
                    new Edge(
                        new CanonicalId("check#capability:check"),
                        EdgeKind.GOVERNS,
                        new CanonicalId("#glob:gone/**"),
                        new Span("specs/check/spec.md", 1, 1),
                        "gone/**",
                        "gone/**",
                        false,
                        new TreeMap<>()))
                .build(),
            Set.of());

    assertThat(gate.run(tree).findings())
        .containsExactly(
            new Finding(
                "symbols",
                "specs/check/spec.md",
                1,
                "glob `gone/**` of capability `check` matches no file"));
  }

  @Test
  void decisionFieldGoverningSectionNoFolderDeclaresGivesNoGlobFinding() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .edge(
                    new Edge(
                        new CanonicalId("shop#decision:D4"),
                        EdgeKind.GOVERNS,
                        new CanonicalId("shop#section:7.3"),
                        new Span("billing/03-decisions.md", 9, 9),
                        "7.3",
                        "7.3",
                        false,
                        new TreeMap<>()))
                .build(),
            Set.of());

    assertThat(gate.run(tree).findings()).isEmpty();
  }

  @Test
  void treeWithNoSourceRootGivesOneNoticeThatNoSymbolWasChecked() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder().document("specs/check/spec.md").build(),
            Set.of(),
            Set.of(NodeKind.DOCUMENT, NodeKind.REQUIREMENT),
            Map.of(),
            Map.of());

    assertThat(gate.run(tree).notices())
        .containsExactly("no configured source root exists, so no code symbol was checked");
  }

  @Test
  void theGateIsNamedSymbols() {
    assertThat(gate.id()).isEqualTo("symbols");
  }

  @Test
  void whenTheGateRunsPageByPageThenItsFindingsEqualItsWholeTreeFindings() {
    FakeSpecTree tree = new TestBrokenTreeBuilder().tree();
    SymbolsGate gate = this.gate;

    List<Finding> pageByPage =
        tree.pages().stream().flatMap(path -> gate.run(tree, path).findings().stream()).toList();

    assertThat(pageByPage).isEqualTo(gate.run(tree).findings());
    assertThat(pageByPage)
        .extracting(Finding::path, Finding::line)
        .containsExactly(tuple("a.md", 6));
  }
}
