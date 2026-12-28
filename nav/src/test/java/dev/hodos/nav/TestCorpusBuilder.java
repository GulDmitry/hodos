package dev.hodos.nav;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.index.IndexNode;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.ArmSpec;
import dev.hodos.core.nav.Variant;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.DocumentTree;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Stream;

final class TestCorpusBuilder {

  static final String SPEC = "specs/check/spec.md";
  private static final String TEXT =
      """
      # check Specification

      ## Requirements

      ### Requirement: Links resolve
      A link SHALL name a file the tree holds.

      ### Requirement: Anchors resolve
      An anchor SHALL name a heading of its file.
      """;

  private final TestCorpusSettingsBuilder settings;
  private final TestChangesBuilder changes;
  private final List<Node> nodes = new ArrayList<>();
  private final List<Edge> edges = new ArrayList<>();
  private final Map<String, String> texts = new HashMap<>();

  TestCorpusBuilder() {
    this(new TestCorpusSettingsBuilder(), new TestChangesBuilder());
  }

  TestCorpusBuilder(TestCorpusSettingsBuilder settings) {
    this(settings, new TestChangesBuilder());
  }

  TestCorpusBuilder(TestChangesBuilder changes) {
    this(new TestCorpusSettingsBuilder(), changes);
  }

  private TestCorpusBuilder(TestCorpusSettingsBuilder settings, TestChangesBuilder changes) {
    this.settings = settings;
    this.changes = changes;
    page(SPEC, TEXT);
    requirement(SPEC, "check#requirement:links-resolve", "check#requirement:links-resolve", 5, 6);
    requirement(
        SPEC, "check#requirement:anchors-resolve", "check#requirement:anchors-resolve", 8, 9);
  }

  TestCorpusBuilder capability(String name) {
    nodes.add(
        new Node(
            new CanonicalId(name + "#capability:" + name),
            NodeKind.CAPABILITY,
            "spec",
            new Span(SPEC, 1, 3),
            new TreeMap<>(Map.of("title", name))));
    return this;
  }

  TestCorpusBuilder page(String path, String text) {
    nodes.add(
        new Node(
            new CanonicalId(path),
            NodeKind.DOCUMENT,
            "spec",
            new Span(path, 1, (int) text.lines().count())));
    texts.put(path, text);
    return this;
  }

  TestCorpusBuilder symbol(String id, String file) {
    nodes.add(new Node(new CanonicalId(id), NodeKind.CODE_SYMBOL, "code", new Span(file, 1, 1)));
    return this;
  }

  TestCorpusBuilder change(String id, String file) {
    nodes.add(new Node(new CanonicalId(id), NodeKind.CHANGE, "spec", new Span(file, 1, 1)));
    return this;
  }

  TestCorpusBuilder link(String from, String reference, String to) {
    edges.add(
        new Edge(
            new CanonicalId(from),
            EdgeKind.LINKS,
            new CanonicalId(to),
            new Span(from, 1, 1),
            reference,
            reference));
    return this;
  }

  SpecTree tree() {
    Map<String, DocumentTree> documents = new HashMap<>(changes.documents());
    return new FakeSpecTree(
        new Graph(
            Stream.concat(nodes.stream(), changes.nodes().stream()).toList(),
            Stream.concat(edges.stream(), changes.edges().stream()).toList(),
            List.of()),
        texts,
        documents);
  }

  ArmTools flatArm(Variant variant) {
    return new ArmTools(
        new ArmSpec(Arm.FLAT, Optional.of(variant)), List.of(corpus(Optional.empty(), 8000)));
  }

  IndexNode node(String id) {
    return corpus(Optional.empty(), 8000).index().nodes().stream()
        .filter(each -> each.id().equals(id))
        .findFirst()
        .orElseThrow();
  }

  Corpus corpus(Optional<String> indexPage, int flatIndexTokens) {
    return settings.corpus(tree(), indexPage, flatIndexTokens);
  }

  TestCorpusBuilder rule(String file, String id) {
    return page(
            file,
            """
            # Spec

            ## Requirements

            ### Requirement: Rule
            A rule SHALL hold.
            """)
        .requirement(file, id, "Rule", 5, 6);
  }

  TestCorpusBuilder requirement(String file, String id, String title, int first, int last) {
    nodes.add(
        new Node(
            new CanonicalId(id),
            NodeKind.REQUIREMENT,
            "spec",
            new Span(file, first, last),
            new TreeMap<>(Map.of("title", title))));
    return this;
  }
}
