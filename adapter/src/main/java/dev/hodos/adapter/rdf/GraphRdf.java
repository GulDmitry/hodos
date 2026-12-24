package dev.hodos.adapter.rdf;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.apache.jena.graph.NodeFactory;
import org.apache.jena.graph.Triple;
import org.apache.jena.sparql.graph.GraphFactory;
import org.apache.jena.vocabulary.RDF;

/**
 * The graph as RDF: a node typed by its kind, each field a literal, each resolved edge a triple
 * named by its kind, all in one namespace.
 */
final class GraphRdf {

  static final String NAMESPACE = "urn:hodos:graph:";
  private static final String NODE = NAMESPACE + "node:";

  org.apache.jena.graph.Graph export(Graph graph) {
    org.apache.jena.graph.Graph rdf = GraphFactory.createDefaultGraph();
    for (Node node : graph.nodes()) {
      org.apache.jena.graph.Node subject = iri(node.id());
      rdf.add(Triple.create(subject, RDF.type.asNode(), term(node.kind().label())));
      node.fields()
          .forEach((name, value) ->
              rdf.add(Triple.create(subject, term(name), NodeFactory.createLiteralString(value))));
    }
    graph.edges().stream()
        .filter(Edge::resolved)
        .forEach(edge ->
            rdf.add(Triple.create(iri(edge.from()), term(edge.kind().label()), iri(edge.to()))));
    return rdf;
  }

  static String named(org.apache.jena.graph.Node node) {
    if (node.isURI() && node.getURI().startsWith(NODE)) {
      return URLDecoder.decode(node.getURI().substring(NODE.length()), StandardCharsets.UTF_8);
    }
    return node.isLiteral() ? node.getLiteralLexicalForm() : node.toString();
  }

  private static org.apache.jena.graph.Node iri(CanonicalId id) {
    return NodeFactory.createURI(
        NODE + URLEncoder.encode(id.value(), StandardCharsets.UTF_8).replace("+", "%20"));
  }

  private static org.apache.jena.graph.Node term(String name) {
    return NodeFactory.createURI(NAMESPACE + name);
  }
}
