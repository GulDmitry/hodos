package dev.hodos.adapter.profile.declare;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.adapter.markdown.DocumentTreeBuilder;
import dev.hodos.adapter.profile.manifest.ManifestFacts;
import dev.hodos.adapter.profile.node.Ruled;
import dev.hodos.adapter.profile.role.FileRole;
import dev.hodos.adapter.profile.role.Roled;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.MemoryDeclarations;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.PageDeclarations;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

class HookFactsTest {

  @Test
  void whenHookedEdgesJoinNodesOfTheTreeThenOnlyTheOnesWithBothEndsStayResolved() {
    CanonicalId one = new CanonicalId("s#a:one");
    CanonicalId two = new CanonicalId("s#a:two");
    CanonicalId gone = new CanonicalId("s#a:gone");
    Span span = new Span("a.md", 3, 3);
    Declared declared =
        new Declared(
            new Roled(
                new DocumentTreeBuilder().read("a.md", "# a\n"),
                new FileRole("part", new TreeMap<>()),
                ""),
            List.of(),
            List.of(
                new Node(one, NodeKind.TERM, "spec", span),
                new Node(two, NodeKind.TERM, "spec", span)),
            List.of(),
            new Fragment(
                List.of(),
                List.of(
                    new Edge(one, EdgeKind.LINKS, two, span, "joined", "t"),
                    new Edge(one, EdgeKind.LINKS, gone, span, "dangling", "t")),
                List.of()),
            new Ruled(List.of(), List.of(), Set.of()));

    Fragment facts =
        new HookFacts().ofTree(List.of(declared), new ManifestFacts(List.of(), Map.of()));

    assertThat(facts.nodes()).extracting(Node::id).containsExactly(one, two);
    assertThat(facts.edges())
        .extracting(Edge::reference, Edge::resolved)
        .containsExactly(tuple("joined", true), tuple("dangling", false));
    assertThat(facts.diagnostics())
        .containsExactly(new Diagnostic("dangling-reference", "dangling", List.of(span)));
  }

  @Test
  void whenOneEdgeDeclaresItsOwnTargetFromTheKnownNodeThenItIsNoDanglingReference() {
    CanonicalId known = new CanonicalId("s#a:known");
    CanonicalId absent = new CanonicalId("s#a:absent");
    CanonicalId other = new CanonicalId("s#a:other");
    Span span = new Span("a.md", 4, 4);
    Declared declared =
        new Declared(
            new Roled(
                new DocumentTreeBuilder().read("a.md", "# a\n"),
                new FileRole("part", new TreeMap<>()),
                ""),
            List.of(),
            List.of(),
            List.of(),
            new Fragment(
                List.of(),
                List.of(
                    new Edge(known, EdgeKind.LINKS, absent, span, "declared", "t")
                        .attributed(Edge.DECLARES, "true"),
                    new Edge(absent, EdgeKind.LINKS, other, span, "declared-from-absent", "t")
                        .attributed(Edge.DECLARES, "true"),
                    new Edge(known, EdgeKind.LINKS, absent, span, "plain", "t")),
                List.of()),
            new Ruled(List.of(), List.of(), Set.of()));

    Fragment facts =
        new HookFacts()
            .against(
                List.of(declared),
                new ManifestFacts(List.of(), Map.of()),
                MemoryDeclarations.of(
                    List.of(
                        new PageDeclarations(
                            List.of(), List.of(), new TreeSet<>(Set.of(known.value()))))));

    assertThat(facts.diagnostics())
        .extracting(Diagnostic::subject)
        .containsExactly("declared-from-absent", "plain");
  }
}
