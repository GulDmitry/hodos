package dev.hodos.adapter.rdf;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.port.Shapes;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import org.apache.jena.atlas.lib.Pair;
import org.apache.jena.graph.Node;
import org.apache.jena.graph.Triple;
import org.apache.jena.riot.Lang;
import org.apache.jena.riot.RDFLanguages;
import org.apache.jena.riot.RDFParser;
import org.apache.jena.riot.RiotException;
import org.apache.jena.riot.system.ErrorHandlerFactory;
import org.apache.jena.shacl.ShaclException;
import org.apache.jena.shacl.ShaclValidator;
import org.apache.jena.shacl.validation.ReportEntry;
import org.apache.jena.shacl.vocabulary.SHACL;
import org.apache.jena.sparql.graph.GraphFactory;

/** SHACL shapes, each file in the RDF notation its extension names, Turtle by default. */
public final class JenaShapes implements Shapes {

  private final SortedMap<String, org.apache.jena.shacl.Shapes> shapes = new TreeMap<>();
  private final GraphRdf rdf = new GraphRdf();

  public JenaShapes(SortedMap<String, String> files) {
    files.forEach((file, text) -> shapes.put(file, parse(file, text)));
  }

  @Override
  public List<Violation> violations(Graph graph) {
    org.apache.jena.graph.Graph data = rdf.export(graph);
    return shapes.entrySet().stream()
        .flatMap(file ->
            ShaclValidator.get().validate(file.getValue(), data).getEntries().stream()
                .map(entry -> violation(file, entry)))
        .distinct()
        .toList();
  }

  private static Violation violation(
      Map.Entry<String, org.apache.jena.shacl.Shapes> file, ReportEntry entry) {
    return new Violation(
        new CanonicalId(GraphRdf.named(entry.focusNode())),
        shape(file.getValue(), entry.source()),
        file.getKey(),
        entry.message());
  }

  private static String shape(org.apache.jena.shacl.Shapes shapes, Node source) {
    Node named =
        source.isURI()
            ? source
            : shapes
                .getGraph()
                .find(Node.ANY, SHACL.property, source)
                .mapWith(Triple::getSubject)
                .filterKeep(Node::isURI)
                .nextOptional()
                .orElse(source);
    if (!named.isURI()) {
      return "an unnamed shape";
    }
    Pair<String, String> prefixed = shapes.getPrefixMap().abbrev(named.getURI());
    return prefixed == null ? named.getURI() : prefixed.getLeft() + ":" + prefixed.getRight();
  }

  private static org.apache.jena.shacl.Shapes parse(String file, String text) {
    Lang lang = RDFLanguages.filenameToLang(file, Lang.TURTLE);
    org.apache.jena.graph.Graph graph = GraphFactory.createDefaultGraph();
    try {
      RDFParser.fromString(text, lang)
          .errorHandler(ErrorHandlerFactory.errorHandlerNoLogging)
          .parse(graph);
      return org.apache.jena.shacl.Shapes.parse(graph);
    } catch (RiotException | ShaclException e) {
      throw new ConfigurationException(file + ": no SHACL shapes read: " + e.getMessage(), e);
    }
  }
}
