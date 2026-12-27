package dev.hodos.core.gate;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.layer.FakeSpecTree;
import dev.hodos.core.port.SpecTree;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class PageGateTest {

  private static final class OnePageFinding implements PageGate {

    @Override
    public String id() {
      return "one";
    }

    @Override
    public GateResult run(SpecTree tree, String path) {
      return new GateResult(
          List.of(new Finding("one", path, 1, "seen")), List.of("tree-level notice"));
    }
  }

  @Test
  void whenTreeHasNoPagesTheGateRunsOnceWithTheEmptyPathAndItsNoticeIsGiven() {
    SpecTree tree =
        new FakeSpecTree(new Graph(List.of(), List.of(), List.of()), Set.of(), Map.of(), Map.of());

    GateResult result = new OnePageFinding().run(tree);

    assertThat(result.findings()).containsExactly(new Finding("one", "", 1, "seen"));
    assertThat(result.notices()).containsExactly("tree-level notice");
  }

  @Test
  void whenTreeHasTwoPagesTheirFindingsAreJoinedAndASharedNoticeAppearsOnce() {
    SpecTree tree =
        new FakeSpecTree(
            new Graph(
                List.of(
                    new Node(
                        new CanonicalId("a"), NodeKind.REQUIREMENT, "spec", new Span("a.md", 1, 1)),
                    new Node(
                        new CanonicalId("b"),
                        NodeKind.REQUIREMENT,
                        "spec",
                        new Span("b.md", 1, 1))),
                List.of(),
                List.of()),
            Set.of(),
            Map.of(),
            Map.of());

    GateResult result = new OnePageFinding().run(tree);

    assertThat(result.findings())
        .containsExactly(
            new Finding("one", "a.md", 1, "seen"), new Finding("one", "b.md", 1, "seen"));
    assertThat(result.notices()).containsExactly("tree-level notice");
  }
}
