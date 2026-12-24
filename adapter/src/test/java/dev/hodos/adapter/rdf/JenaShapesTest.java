package dev.hodos.adapter.rdf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.Shapes;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class JenaShapesTest {

  @Test
  void requirementMentioningNoTermUnderShapeAskingForOneIsReportedNamingItAndTheShape() {
    String termShape =
        """
        @prefix sh: <http://www.w3.org/ns/shacl#> .
        @prefix h: <urn:hodos:graph:> .
        @prefix ex: <urn:example:> .
        ex:MentionsATerm a sh:NodeShape ;
          sh:targetClass h:requirement ;
          sh:property [
            sh:path h:mentions ;
            sh:qualifiedValueShape [ sh:class h:term ] ;
            sh:qualifiedMinCount 1 ;
            sh:message "names no term"
          ] .
        """;
    CanonicalId term = new CanonicalId("glossary#term:order");
    CanonicalId named = new CanonicalId("orders#requirement:list");
    CanonicalId silent = new CanonicalId("orders#requirement:pay");
    Span span = new Span("specs/orders/spec.md", 3, 3);
    Graph graph =
        new Graph(
            List.of(
                new Node(term, NodeKind.TERM, "spec", span),
                new Node(named, NodeKind.REQUIREMENT, "spec", span),
                new Node(silent, NodeKind.REQUIREMENT, "spec", span)),
            List.of(new Edge(named, EdgeKind.MENTIONS, term, span, "order", "order")),
            List.of());

    List<Shapes.Violation> violations =
        new JenaShapes(new TreeMap<>(Map.of("rules/terms.ttl", termShape))).violations(graph);

    assertThat(violations)
        .containsExactly(
            new Shapes.Violation(silent, "ex:MentionsATerm", "rules/terms.ttl", "names no term"));
  }

  @Test
  void shapeFileThatDoesNotParseIsRefusedNamingTheFile() {
    SortedMap<String, String> files = new TreeMap<>(Map.of("rules/broken.ttl", "ex:Shape a ."));

    assertThatThrownBy(() -> new JenaShapes(files))
        .isInstanceOf(ConfigurationException.class)
        .hasMessageStartingWith("rules/broken.ttl: ");
  }

  @Test
  void titleLongerThanItsShapeAllowsIsReportedAsTheValueAsWritten() {
    Graph graph =
        new Graph(
            List.of(
                new Node(
                    new CanonicalId("orders#requirement:list"),
                    NodeKind.REQUIREMENT,
                    "spec",
                    new Span("specs/orders/spec.md", 3, 3),
                    new TreeMap<>(Map.of("title", "Orders are listed")))),
            List.of(),
            List.of());
    String shortTitle =
        """
        @prefix sh: <http://www.w3.org/ns/shacl#> .
        <urn:example:ShortTitle> a sh:NodeShape ;
          sh:targetObjectsOf <urn:hodos:graph:title> ;
          sh:maxLength 6 ;
          sh:message "too long" .
        """;

    List<Shapes.Violation> violations =
        new JenaShapes(new TreeMap<>(Map.of("rules/titles.ttl", shortTitle))).violations(graph);

    assertThat(violations)
        .containsExactly(
            new Shapes.Violation(
                new CanonicalId("Orders are listed"),
                "urn:example:ShortTitle",
                "rules/titles.ttl",
                "too long"));
  }
}
