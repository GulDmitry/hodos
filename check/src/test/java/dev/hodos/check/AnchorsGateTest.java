package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class AnchorsGateTest {

  @Test
  void aCodeMentionOfAnIdNoSpecDefinesIsReportedWithItsFileLineAndId() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .document("src/shop/Checkout.src")
                .edge(
                    new Edge(
                        CanonicalId.namespaced("", "code", "Checkout"),
                        EdgeKind.REALIZES,
                        CanonicalId.namespaced("", "id", "ABC-99"),
                        new Span("src/shop/Checkout.src", 12, 12),
                        "ABC-99",
                        "ABC-99",
                        false,
                        new TreeMap<>()))
                .edge(
                    new Edge(
                        CanonicalId.namespaced("", "code", "Checkout"),
                        EdgeKind.REALIZES,
                        CanonicalId.declared("specs/shop.md", "ABC-42"),
                        new Span("src/shop/Checkout.src", 3, 3),
                        "ABC-42",
                        "ABC-42"))
                .build(),
            Set.of());

    assertThat(new AnchorsGate(true).run(tree).findings())
        .containsExactly(
            new Finding(
                "anchors",
                "src/shop/Checkout.src",
                12,
                "id `ABC-99` named in code is declared by no node, or by more than one"));
  }

  @Test
  void aProfileDeclaringNoCodeMentionGivesOneNotice() {
    GateResult result =
        new AnchorsGate(false)
            .run(new FakeSpecTree(new TestGraphBuilder().document("a.md").build(), Set.of()));

    assertThat(result.findings()).isEmpty();
    assertThat(result.notices()).hasSize(1);
  }

  @Test
  void theGateIsNamedAnchors() {
    assertThat(new AnchorsGate(true).id()).isEqualTo("anchors");
  }

  @Test
  void anUnresolvedRealizesEdgeOfTheNodeThatIsNotCodeIsNotReported() {
    FakeSpecTree tree =
        new FakeSpecTree(
            new TestGraphBuilder()
                .edge(
                    new Edge(
                        CanonicalId.declared("specs/shop.md", "R1"),
                        EdgeKind.REALIZES,
                        CanonicalId.namespaced("", "id", "ABC-99"),
                        new Span("specs/shop.md", 5, 5),
                        "ABC-99",
                        "ABC-99",
                        false,
                        new TreeMap<>()))
                .build(),
            Set.of());

    assertThat(new AnchorsGate(true).run(tree).findings()).isEmpty();
  }

  @Test
  void whenTheGateRunsPageByPageThenItsFindingsEqualItsWholeTreeFindings() {
    FakeSpecTree tree = new TestBrokenTreeBuilder().tree();
    AnchorsGate gate = new AnchorsGate(true);

    List<Finding> pageByPage =
        tree.pages().stream().flatMap(path -> gate.run(tree, path).findings().stream()).toList();

    assertThat(pageByPage).isEqualTo(gate.run(tree).findings());
    assertThat(pageByPage)
        .extracting(Finding::path, Finding::line)
        .containsExactly(tuple("src/A.src", 2));
  }
}
