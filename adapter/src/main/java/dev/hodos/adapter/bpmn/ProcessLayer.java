package dev.hodos.adapter.bpmn;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.LayerSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import javax.xml.stream.XMLStreamException;
import org.jspecify.annotations.Nullable;

/**
 * The business processes of BPMN files and the decisions of DMN files. A process is an entity, a
 * task, event or gateway a state of it, a sequence flow a transition between two states; a service
 * task naming a class or a bean realizes that symbol. A file with a document type declaration is
 * refused, as XML with external entities reads files the tree does not hold.
 */
public final class ProcessLayer implements LayerSource {

  public static final String ID = "processes";

  private final SortedMap<String, String> files;
  private @Nullable Graph read;

  public ProcessLayer(SortedMap<String, String> files) {
    this.files = new TreeMap<>(files);
  }

  @Override
  public Set<NodeKind> kinds() {
    return files.isEmpty()
        ? Set.of()
        : Set.of(NodeKind.ENTITY, NodeKind.STATE, NodeKind.TRANSITION);
  }

  @Override
  public Graph facts() {
    Graph facts = read;
    if (facts == null) {
      facts = build();
      read = facts;
    }
    return facts;
  }

  @Override
  public Optional<CanonicalId> named(String word) {
    return facts().nodes().stream().map(Node::id).filter(id -> held(id, word)).findFirst();
  }

  private static boolean held(CanonicalId id, String word) {
    return id.local()
        .filter(local -> local.substring(local.indexOf(':') + 1).equals(word))
        .isPresent();
  }

  private Graph build() {
    List<Node> nodes = new ArrayList<>();
    List<Edge> edges = new ArrayList<>();
    List<Diagnostic> diagnostics = new ArrayList<>();
    files.forEach((file, text) -> read(file, text, nodes, edges, diagnostics));
    return new Graph(nodes, edges, diagnostics);
  }

  private static void read(
      String file, String text, List<Node> nodes, List<Edge> edges, List<Diagnostic> diagnostics) {
    if (text.contains("<!DOCTYPE")) {
      diagnostics.add(
          new Diagnostic(
              "parse-error",
              "a document type declaration is refused",
              List.of(new Span(file, 1, 1))));
      return;
    }
    try {
      BpmnReader.read(file, text, nodes, edges);
    } catch (XMLStreamException e) {
      int line = e.getLocation() == null ? 1 : e.getLocation().getLineNumber();
      diagnostics.add(
          new Diagnostic(
              "parse-error", String.valueOf(e.getMessage()), List.of(new Span(file, line, line))));
    }
  }
}
