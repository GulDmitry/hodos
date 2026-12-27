package dev.hodos.check;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.Set;
import java.util.TreeMap;

final class TestBrokenTreeBuilder {

  FakeSpecTree tree() {
    return new FakeSpecTree(
        new TestGraphBuilder()
            .document("a.md")
            .document("b.md", "intro")
            .node("src/A.src", NodeKind.CODE_SYMBOL)
            .link("a.md", 3, "gone.md", "gone.md")
            .link("b.md", 4, "a.md#missing", "a.md#missing")
            .diagnostic("dangling-reference", "R99", new Span("b.md", 9, 9))
            .edge(
                new Edge(
                    new CanonicalId("a.md#requirement:one"),
                    EdgeKind.MENTIONS,
                    new CanonicalId("#code:Gone"),
                    new Span("a.md", 6, 6),
                    "Gone",
                    "Gone",
                    false,
                    new TreeMap<>()))
            .edge(
                new Edge(
                    CanonicalId.namespaced("", "code", "A"),
                    EdgeKind.REALIZES,
                    CanonicalId.namespaced("", "id", "ABC-99"),
                    new Span("src/A.src", 2, 2),
                    "ABC-99",
                    "ABC-99",
                    false,
                    new TreeMap<>()))
            .build(),
        Set.of());
  }
}
