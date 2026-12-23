package dev.hodos.adapter.profile;

import dev.hodos.adapter.yaml.StrictYaml;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.GraphBuilder;
import dev.hodos.core.graph.Node;
import java.util.Locale;
import java.util.SortedMap;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;

final class GraphYaml {

  private static final JsonNodeFactory JSON = JsonNodeFactory.instance;

  private final StrictYaml yaml = new StrictYaml();

  String write(Fragment facts) {
    Graph graph = new GraphBuilder().add(facts).build();
    ObjectNode written = JSON.objectNode();
    graph.nodes().forEach(node -> written.withArray("nodes").add(node(node)));
    graph.edges().forEach(edge -> written.withArray("edges").add(edge(edge)));
    graph
        .diagnostics()
        .forEach(diagnostic -> written.withArray("diagnostics").add(diagnostic(diagnostic)));
    return yaml.write(written);
  }

  GraphEntries read(String text) {
    JsonNode read = yaml.read(text);
    return new GraphEntries(
        read.path("nodes").valueStream().toList(),
        read.path("edges").valueStream().toList(),
        read.path("diagnostics").valueStream().toList());
  }

  private ObjectNode node(Node node) {
    ObjectNode written = JSON.objectNode();
    written.put("id", node.id().value());
    written.put("kind", name(node.kind()));
    written.put("file", node.span().file());
    written.put("lines", node.span().firstLine() + "-" + node.span().lastLine());
    written.set("fields", map(node.fields()));
    return written;
  }

  private ObjectNode edge(Edge edge) {
    ObjectNode written = JSON.objectNode();
    written.put("from", edge.from().value());
    written.put("kind", name(edge.kind()));
    written.put("to", edge.to().value());
    written.put("file", edge.span().file());
    written.put("line", edge.span().firstLine());
    if (!edge.resolved()) {
      written.put("resolved", false);
    }
    if (!edge.attributes().isEmpty()) {
      written.set("attrs", map(edge.attributes()));
    }
    return written;
  }

  private ObjectNode diagnostic(Diagnostic diagnostic) {
    ObjectNode written = JSON.objectNode();
    written.put("code", diagnostic.code());
    written.put("subject", diagnostic.subject());
    written.put("file", diagnostic.spans().getFirst().file());
    written.put("line", diagnostic.spans().getFirst().firstLine());
    return written;
  }

  private ObjectNode map(SortedMap<String, String> values) {
    ObjectNode written = JSON.objectNode();
    values.forEach(written::put);
    return written;
  }

  private static String name(Enum<?> kind) {
    return kind.name().toLowerCase(Locale.ROOT).replace('_', '-');
  }
}
