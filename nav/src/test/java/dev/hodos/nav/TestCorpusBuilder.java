package dev.hodos.nav;

import dev.hodos.core.config.Caps;
import dev.hodos.core.config.TokenCaps;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.index.ConcernRule;
import dev.hodos.core.index.ConcernVocabulary;
import dev.hodos.core.index.Dense;
import dev.hodos.core.index.GeneratedSummary;
import dev.hodos.core.index.IndexCompiler;
import dev.hodos.core.index.IndexMeta;
import dev.hodos.core.index.IndexNode;
import dev.hodos.core.index.Summaries;
import dev.hodos.core.index.Summary;
import dev.hodos.core.nav.Arm;
import dev.hodos.core.nav.ArmSpec;
import dev.hodos.core.nav.Variant;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Heading;
import dev.hodos.core.tree.Passage;
import dev.hodos.core.tree.Text;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

final class TestCorpusBuilder {

  private static final String SPEC = "specs/check/spec.md";
  private static final String TEXT =
      """
      # check Specification

      ## Requirements

      ### Requirement: Links resolve
      A link SHALL name a file the tree holds.

      ### Requirement: Anchors resolve
      An anchor SHALL name a heading of its file.
      """;

  private final List<Node> nodes = new ArrayList<>();
  private final List<Edge> edges = new ArrayList<>();
  private final Map<String, String> texts = new HashMap<>();
  private Dense dense = Dense.off();
  private Optional<Set<String>> concerns = Optional.empty();
  private List<GeneratedSummary> generated = List.of();
  private final Map<String, DocumentTree> documents = new HashMap<>();

  TestCorpusBuilder() {
    page(SPEC, TEXT);
    requirement("check#requirement:links-resolve", "check#requirement:links-resolve", 5, 6);
    requirement("check#requirement:anchors-resolve", "check#requirement:anchors-resolve", 8, 9);
  }

  TestCorpusBuilder dense(Dense ranked) {
    dense = ranked;
    return this;
  }

  TestCorpusBuilder concerns(Set<String> ids) {
    concerns = Optional.of(ids);
    return this;
  }

  TestCorpusBuilder generated(List<GeneratedSummary> kept) {
    generated = kept;
    return this;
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

  TestCorpusBuilder change(String name, String sentence) {
    return proposal(name, sentence, Map.of(Node.ARCHIVED, "true"));
  }

  TestCorpusBuilder proposal(String name, String sentence, Map<String, String> fields) {
    String file = "changes/archive/" + name + "/proposal.md";
    nodes.add(
        new Node(
            new CanonicalId("changes/archive#change:" + name),
            NodeKind.CHANGE,
            "spec",
            new Span(file, 1, 3),
            new TreeMap<>(fields)));
    documents.put(
        file,
        new DocumentTree(
            file,
            Optional.empty(),
            List.of(
                new Heading(1, List.of(new Text(name, new Span(file, 1, 1))), new Span(file, 1, 1)),
                new Passage(
                    List.of(new Text(sentence, new Span(file, 3, 3))), new Span(file, 3, 3)))));
    return this;
  }

  TestCorpusBuilder delta(
      String name, String requirement, String title, Map<String, String> attributes) {
    edges.add(
        new Edge(
            new CanonicalId("changes/archive#change:" + name),
            EdgeKind.SPECIFIES,
            new CanonicalId(requirement),
            new Span("changes/archive/" + name + "/specs/check/spec.md", 1, 1),
            "Requirement: " + title,
            title,
            true,
            new TreeMap<>(attributes)));
    return this;
  }

  SpecTree tree() {
    return new FakeSpecTree(new Graph(nodes, edges, List.of()), texts, documents);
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
    SpecTree tree = tree();
    return new Corpus(
        "abc",
        new IndexCompiler(new Summary(200))
            .compile(tree, IndexMeta.of("abc-25", "openspec@1", "", new TreeMap<>())),
        tree,
        new Caps(200, flatIndexTokens, new TokenCaps(2000, 2000, 2000, 2000, 2000), 5, 3, 10),
        indexPage,
        () -> dense,
        new Summaries(generated),
        concerns,
        new ConcernRule(ConcernVocabulary.none()));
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

  TestCorpusBuilder requirement(String id, String title, int first, int last) {
    return requirement(SPEC, id, title, first, last);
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
