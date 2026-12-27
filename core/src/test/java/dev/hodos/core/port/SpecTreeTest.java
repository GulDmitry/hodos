package dev.hodos.core.port;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.GraphBuilder;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.List;
import org.junit.jupiter.api.Test;

class SpecTreeTest {

  @Test
  void whenOnePageOfTwoPageTreeIsAskedThenItGivesItsNodesOutgoingEdgesAndItsDiagnostics() {
    Node first =
        new Node(
            new CanonicalId("a#requirement:x"),
            NodeKind.REQUIREMENT,
            "spec",
            new Span("a.md", 1, 2));
    Node second =
        new Node(
            new CanonicalId("b#requirement:y"),
            NodeKind.REQUIREMENT,
            "spec",
            new Span("b.md", 1, 2));
    Edge leaving =
        new Edge(
            first.id(), EdgeKind.MENTIONS, second.id(), new Span("a.md", 2, 2), "b.md", "b.md");
    Edge other =
        new Edge(
            second.id(), EdgeKind.MENTIONS, first.id(), new Span("b.md", 2, 2), "a.md", "a.md");
    Diagnostic broken = new Diagnostic("duplicate-id", "x", List.of(new Span("b.md", 1, 1)));
    SpecTree tree =
        new FakeGraphTree(
            new GraphBuilder()
                .add(new Fragment(List.of(first, second), List.of(leaving, other), List.of(broken)))
                .build());

    SpecPage page = tree.page("a.md");

    assertThat(tree.pages()).containsExactly("a.md", "b.md");
    assertThat(page.nodes()).containsExactly(first);
    assertThat(page.edges()).containsExactly(leaving);
    assertThat(page.diagnostics()).isEmpty();
    assertThat(tree.page("b.md").diagnostics()).containsExactly(broken);
  }
}
