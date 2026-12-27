package dev.hodos.core.layer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.tree.Block;
import dev.hodos.core.tree.Code;
import dev.hodos.core.tree.Comment;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Passage;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class LayerTreeTest {

  @Test
  void requirementOrScenarioNamingOperationsSpecifiesEachLayerNamesResolvedOnlyWhenItHoldsIt() {
    Node held =
        new Node(
            new CanonicalId("#operation:GET /orders"),
            NodeKind.OPERATION,
            "api",
            new Span("api/contract.yaml", 4, 7));
    LayerTree tree =
        new LayerTree(
            new FakeSpecTree(
                new Graph(
                    List.of(
                        new Node(
                            new CanonicalId("orders#requirement:list"),
                            NodeKind.REQUIREMENT,
                            "spec",
                            new Span("specs/orders/spec.md", 1, 3)),
                        new Node(
                            new CanonicalId("orders#requirement:list/a-list"),
                            NodeKind.SCENARIO,
                            "spec",
                            new Span("specs/orders/spec.md", 3, 3)),
                        new Node(
                            new CanonicalId("specs/billing/spec.md"),
                            NodeKind.DOCUMENT,
                            "spec",
                            new Span("specs/billing/spec.md", 1, 9))),
                    List.of(),
                    List.of()),
                Set.of(NodeKind.REQUIREMENT),
                Map.of(
                    "specs/orders/spec.md",
                    new DocumentTree(
                        "specs/orders/spec.md",
                        Optional.empty(),
                        List.of(
                            new Passage(
                                List.of(
                                    new Code("GET /orders", new Span("specs/orders/spec.md", 2, 2)),
                                    new Code(
                                        "POST /refunds", new Span("specs/orders/spec.md", 2, 2)),
                                    new Code(
                                        "DELETE /orders", new Span("specs/orders/spec.md", 2, 2))),
                                new Span("specs/orders/spec.md", 2, 2)),
                            new Passage(
                                List.of(
                                    new Code(
                                        "GET /orders", new Span("specs/orders/spec.md", 3, 3))),
                                new Span("specs/orders/spec.md", 3, 3))))),
                Map.of()),
            List.of(
                new FakeLayerSource(
                    Set.of(NodeKind.OPERATION),
                    new Graph(List.of(held), List.of(), List.of()),
                    Map.of(
                        "GET /orders",
                        held.id(),
                        "POST /refunds",
                        new CanonicalId("#operation:POST /refunds"))),
                new FakeLayerSource(
                    Set.of(),
                    new Graph(List.of(), List.of(), List.of()),
                    Map.of("DELETE /orders", new CanonicalId("#operation:DELETE /orders")))));

    Graph graph = tree.graph();

    assertThat(graph.nodes()).contains(held);
    assertThat(graph.edges())
        .containsExactly(
            new Edge(
                new CanonicalId("orders#requirement:list"),
                EdgeKind.SPECIFIES,
                held.id(),
                new Span("specs/orders/spec.md", 2, 2),
                "GET /orders",
                "GET /orders"),
            new Edge(
                new CanonicalId("orders#requirement:list"),
                EdgeKind.SPECIFIES,
                held.id(),
                new Span("specs/orders/spec.md", 3, 3),
                "GET /orders",
                "GET /orders"),
            new Edge(
                new CanonicalId("orders#requirement:list"),
                EdgeKind.SPECIFIES,
                new CanonicalId("#operation:POST /refunds"),
                new Span("specs/orders/spec.md", 2, 2),
                "POST /refunds",
                "POST /refunds",
                false,
                new TreeMap<>()));
    assertThat(tree.kinds()).containsExactlyInAnyOrder(NodeKind.REQUIREMENT, NodeKind.OPERATION);
  }

  @Test
  void parseErrorOfLayerStopsTheRunNamingTheFile() {
    LayerTree tree =
        new LayerTree(
            new FakeSpecTree(
                new Graph(List.of(), List.of(), List.of()), Set.of(), Map.of(), Map.of()),
            List.of(
                new FakeLayerSource(
                    Set.of(NodeKind.OPERATION),
                    new Graph(
                        List.of(),
                        List.of(),
                        List.of(
                            new Diagnostic(
                                "parse-error",
                                "expected a mapping",
                                List.of(new Span("api/contract.yaml", 3, 3))))),
                    Map.of())));

    assertThatThrownBy(tree::graph)
        .isInstanceOf(ConfigurationException.class)
        .hasMessage("api/contract.yaml:3: does not parse: expected a mapping");
  }

  @Test
  void layerTreeHoldsTheFilesPagesAndTextsOfTheTreeItWraps() {
    DocumentTree page = new DocumentTree("README.md", Optional.empty(), List.of());
    LayerTree tree =
        new LayerTree(
            new FakeSpecTree(
                new Graph(List.of(), List.of(), List.of()),
                Set.of(),
                Map.of("README.md", page),
                Map.of("api/contract.yaml", "contract: 3.1.0")),
            List.of());

    assertThat(tree.holds("api/contract.yaml")).isTrue();
    assertThat(tree.holds("README.md")).isFalse();
    assertThat(tree.document("README.md")).contains(page);
    assertThat(tree.text("api/contract.yaml")).contains("contract: 3.1.0");
  }

  @Test
  void edgeOfOneLayerReachesTheGraphBesideItsNodes() {
    CanonicalId web = new CanonicalId("#container:shop/web");
    Edge partOf =
        new Edge(
            web,
            EdgeKind.PART_OF,
            new CanonicalId("#system:shop"),
            new Span("model/workspace.json", 4, 6),
            "#system:shop",
            "");
    LayerTree tree =
        new LayerTree(
            new FakeSpecTree(
                new Graph(List.of(), List.of(), List.of()), Set.of(), Map.of(), Map.of()),
            List.of(
                new FakeLayerSource(
                    Set.of(NodeKind.CONTAINER),
                    new Graph(List.of(), List.of(partOf), List.of()),
                    Map.of())));

    assertThat(tree.graph().edges()).containsExactly(partOf);
  }

  @Test
  void requirementSpecifiesOnlyCodeOfItsOwnScenariosOfItsOwnFile() {
    Node held =
        new Node(
            new CanonicalId("#operation:GET /orders"),
            NodeKind.OPERATION,
            "api",
            new Span("api/contract.yaml", 4, 7));
    String file = "specs/orders/spec.md";
    List<Code> codes =
        List.of(
            new Code("GET /orders", new Span(file, 1, 1)),
            new Code("GET /orders", new Span(file, 3, 3)),
            new Code("GET /orders", new Span(file, 5, 5)),
            new Code("GET /orders", new Span(file, 8, 8)));
    LayerTree tree =
        new LayerTree(
            new FakeSpecTree(
                new Graph(
                    List.of(
                        new Node(
                            new CanonicalId("orders#requirement:list"),
                            NodeKind.REQUIREMENT,
                            "spec",
                            new Span(file, 1, 5)),
                        new Node(
                            new CanonicalId("orders#requirement:list/first"),
                            NodeKind.SCENARIO,
                            "spec",
                            new Span(file, 1, 2)),
                        new Node(
                            new CanonicalId("orders#requirement:list/last"),
                            NodeKind.SCENARIO,
                            "spec",
                            new Span(file, 4, 5)),
                        new Node(
                            new CanonicalId("orders#requirement:list/after"),
                            NodeKind.SCENARIO,
                            "spec",
                            new Span(file, 7, 8)),
                        new Node(
                            new CanonicalId("specs/other/spec.md"),
                            NodeKind.SCENARIO,
                            "spec",
                            new Span("specs/other/spec.md", 2, 3)),
                        new Node(
                            new CanonicalId("specs/orders/note"),
                            NodeKind.DOCUMENT,
                            "spec",
                            new Span(file, 3, 3))),
                    List.of(),
                    List.of()),
                Set.of(NodeKind.REQUIREMENT),
                Map.of(
                    file,
                    new DocumentTree(
                        file,
                        Optional.empty(),
                        codes.stream()
                            .<Block>map(code -> new Passage(List.of(code), code.span()))
                            .toList()),
                    "specs/other/spec.md",
                    new DocumentTree(
                        "specs/other/spec.md",
                        Optional.empty(),
                        List.of(
                            new Passage(
                                List.of(
                                    new Code("GET /orders", new Span("specs/other/spec.md", 2, 2))),
                                new Span("specs/other/spec.md", 2, 2))))),
                Map.of()),
            List.of(
                new FakeLayerSource(
                    Set.of(NodeKind.OPERATION),
                    new Graph(List.of(held), List.of(), List.of()),
                    Map.of("GET /orders", held.id()))));

    assertThat(tree.graph().edges())
        .extracting(edge -> edge.span().file() + ":" + edge.span().firstLine())
        .containsExactlyInAnyOrder(file + ":1", file + ":5");
  }

  @Test
  void layerThatReadNoFileUnparsedStaysInTheGraphAndStopsNothing() {
    Diagnostic unparsed =
        new Diagnostic(Diagnostic.UNPARSED_SOURCE, "a.src", List.of(new Span("a.src", 1, 1)));
    Diagnostic broken = new Diagnostic("parse-error", "b.yaml", List.of(new Span("b.yaml", 1, 1)));
    LayerTree tree =
        new LayerTree(
            new FakeSpecTree(
                new Graph(List.of(), List.of(), List.of()), Set.of(), Map.of(), Map.of()),
            List.of(
                new FakeLayerSource(
                    Set.of(NodeKind.OPERATION),
                    new Graph(List.of(), List.of(), List.of(unparsed)),
                    Map.of()),
                new FakeLayerSource(
                    Set.of(), new Graph(List.of(), List.of(), List.of(broken)), Map.of())));

    assertThat(tree.graph().diagnostics()).containsExactly(unparsed);
  }

  @Test
  void commentsOfOnePageComeFromTheTreeItWraps() {
    Comment note = new Comment("todo", new Span("README.md", 2, 2));
    LayerTree tree =
        new LayerTree(
            new FakeSpecTree(
                new Graph(List.of(), List.of(), List.of()),
                Set.of(),
                Map.of(),
                Map.of(),
                Map.of("README.md", List.of(note))),
            List.of());

    assertThat(tree.comments("README.md")).containsExactly(note);
  }
}
