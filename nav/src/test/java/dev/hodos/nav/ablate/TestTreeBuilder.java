package dev.hodos.nav.ablate;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.FencedBlock;
import dev.hodos.nav.FakeSpecTree;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

final class TestTreeBuilder {

  private final List<Node> nodes = new ArrayList<>();
  private final List<Edge> edges = new ArrayList<>();
  private final Map<String, String> texts = new HashMap<>();
  private final Map<String, DocumentTree> documents = new HashMap<>();

  TestTreeBuilder() {
    page("index.md", "# Index\n\n[Sign in](specs/a.md)\n[Terms](glossary.md)\n");
    page(
        "specs/a.md",
        """
        # a

        ### Requirement: Sign in
        A user SHALL sign in.
        #### Scenario: Password
        - **WHEN** the password holds

        ### Requirement: Sign out
        A user SHALL sign out.
        """);
    page(
        "glossary.md",
        """
        # Glossary

        | Term | Definition |
        |---|---|
        | Session | A login's lifetime. |
        | Token | A login's proof. |
        """);
    link("index.md", 3, "specs/a.md", "Sign in");
    link("index.md", 4, "glossary.md", "Terms");
    node(NodeKind.REQUIREMENT, "a#sign-in", "specs/a.md", 3, 6, "Sign in");
    node(NodeKind.SCENARIO, "a#password", "specs/a.md", 5, 6, "Password");
    node(NodeKind.REQUIREMENT, "a#sign-out", "specs/a.md", 8, 9, "Sign out");
    node(NodeKind.TERM, "#term:Session", "glossary.md", 5, 5, "Session");
    node(NodeKind.TERM, "#term:Token", "glossary.md", 6, 6, "Token");
  }

  TestTreeBuilder unwritten(int line, String target) {
    link("index.md", line, target, target);
    return this;
  }

  TestTreeBuilder written(String path, String text) {
    page(path, text);
    return this;
  }

  TestTreeBuilder linking(String path, String text, String target) {
    page(path, text);
    link(path, 1, target, target);
    return this;
  }

  TestTreeBuilder fenced(String path, int first, int last) {
    documents.put(
        path,
        new DocumentTree(
            path, Optional.empty(), List.of(new FencedBlock("", "", new Span(path, first, last)))));
    return this;
  }

  TestTreeBuilder without(String id) {
    nodes.removeIf(node -> node.id().value().equals(id));
    return this;
  }

  SpecTree tree() {
    return new FakeSpecTree(new Graph(nodes, edges, List.of()), texts, documents);
  }

  private void page(String path, String text) {
    nodes.add(
        new Node(
            new CanonicalId(path),
            NodeKind.DOCUMENT,
            "spec",
            new Span(path, 1, (int) text.lines().count())));
    texts.put(path, text);
  }

  private void link(String from, int line, String target, String text) {
    edges.add(
        new Edge(
            new CanonicalId(from),
            EdgeKind.LINKS,
            new CanonicalId(target),
            new Span(from, line, line),
            target,
            text));
  }

  private void node(NodeKind kind, String id, String file, int first, int last, String title) {
    nodes.add(
        new Node(
            new CanonicalId(id),
            kind,
            "spec",
            new Span(file, first, last),
            new TreeMap<>(Map.of("title", title))));
  }
}
