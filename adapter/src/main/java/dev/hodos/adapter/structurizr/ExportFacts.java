package dev.hodos.adapter.structurizr;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import org.jspecify.annotations.Nullable;

final class ExportFacts {

  private static final String LAYER = "architecture";
  private static final String NAME = "name";
  private static final String ID = "id";

  private final String file;
  private final Collected out;
  private final Map<String, CanonicalId> ids = new HashMap<>();
  private final Map<String, Node> held = new HashMap<>();

  ExportFacts(String file, Collected out) {
    this.file = file;
    this.out = out;
  }

  void instance(Element instance, String path) {
    CanonicalId container = ids.get(instance.scalar("containerId").orElse(""));
    if (container == null) {
      out.diagnostics()
          .add(
              new Diagnostic(
                  "parse-error",
                  "instance "
                      + instance.scalar(ID).orElse("?")
                      + " runs no container the model holds",
                  List.of(span(instance))));
      return;
    }
    String name = container.local().orElse("").substring("container:".length());
    Node node =
        new Node(
            CanonicalId.namespaced("", NodeKind.INSTANCE.label(), path + "/" + name),
            NodeKind.INSTANCE,
            LAYER,
            span(instance));
    out.nodes().add(node);
    out.edges().add(edge(node.id(), EdgeKind.RUNS, container, span(instance), ""));
  }

  Node add(Element element, NodeKind kind, String path, Optional<Node> parent) {
    CanonicalId id = CanonicalId.namespaced("", kind.label(), path);
    SortedMap<String, String> fields = new TreeMap<>();
    element
        .scalar(WorkspaceLayer.TECHNOLOGY)
        .ifPresent(value -> fields.put(WorkspaceLayer.TECHNOLOGY, value));
    element
        .scalar(WorkspaceLayer.DESCRIPTION)
        .ifPresent(value -> fields.put(WorkspaceLayer.DESCRIPTION, value));
    element.scalar(WorkspaceLayer.TAGS).ifPresent(value -> fields.put(WorkspaceLayer.TAGS, value));
    element.scalar(WorkspaceLayer.URL).ifPresent(value -> fields.put(WorkspaceLayer.URL, value));
    element
        .scalar(WorkspaceLayer.GROUP)
        .ifPresent(value -> fields.put(WorkspaceLayer.GROUP, value));
    element.properties().forEach((key, value) -> fields.put(WorkspaceLayer.PROPERTY + key, value));
    Node node = new Node(id, kind, LAYER, span(element), fields);
    if (held.putIfAbsent(id.value(), node) != null) {
      out.diagnostics()
          .add(
              new Diagnostic(
                  "parse-error",
                  "the export names " + kind.label() + " `" + path + "` twice",
                  List.of(span(element))));
      return node;
    }
    out.nodes().add(node);
    element.scalar(ID).ifPresent(written -> ids.put(written, id));
    parent.ifPresent(up -> out.edges().add(edge(id, EdgeKind.PART_OF, up.id(), span(element), "")));
    return node;
  }

  void relationships(Element source) {
    CanonicalId from = ids.get(source.scalar(ID).orElse(""));
    source.list("relationships").forEach(relationship -> relationship(from, relationship));
  }

  private void relationship(@Nullable CanonicalId from, Element relationship) {
    CanonicalId to = ids.get(relationship.scalar("destinationId").orElse(""));
    if (from != null && to != null) {
      Edge edge =
          edge(
              from,
              EdgeKind.DEPENDS_ON,
              to,
              span(relationship),
              relationship.scalar(WorkspaceLayer.DESCRIPTION).orElse(""));
      for (String attribute : List.of(WorkspaceLayer.TECHNOLOGY, WorkspaceLayer.TAGS)) {
        if (relationship.scalar(attribute).isPresent()) {
          edge = edge.attributed(attribute, relationship.scalar(attribute).get());
        }
      }
      out.edges().add(edge);
    }
  }

  private Span span(Element element) {
    return new Span(file, element.first(), element.last());
  }

  private static Edge edge(
      CanonicalId from, EdgeKind kind, CanonicalId to, Span span, String text) {
    return new Edge(from, kind, to, span, to.value(), text);
  }

  static String name(Element element) {
    return element.scalar(NAME).orElse("");
  }
}
