package dev.hodos.adapter.structurizr;

import dev.hodos.adapter.yaml.YamlMappers;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.LayerSource;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import org.jspecify.annotations.Nullable;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.dataformat.yaml.YAMLMapper;

/**
 * The architecture model of a Structurizr workspace export: systems, containers and components,
 * each part of its parent, relationships as {@code depends-on} edges naming their technology and
 * tags, deployment instances that {@code run} their container.
 */
public final class WorkspaceLayer implements LayerSource {

  public static final String TECHNOLOGY = "technology";
  public static final String DESCRIPTION = "description";
  public static final String TAGS = "tags";
  public static final String URL = "url";
  public static final String GROUP = "group";
  public static final String PROPERTY = "property.";

  private static final String LAYER = "architecture";
  private static final String NAME = "name";
  private static final String ID = "id";

  private final YAMLMapper mapper = YamlMappers.readingLayerFiles();
  private final SortedMap<String, String> exports;
  private @Nullable Graph read;

  public WorkspaceLayer(SortedMap<String, String> exports) {
    this.exports = new TreeMap<>(exports);
  }

  @Override
  public Set<NodeKind> kinds() {
    return exports.isEmpty()
        ? Set.of()
        : EnumSet.of(NodeKind.SYSTEM, NodeKind.CONTAINER, NodeKind.COMPONENT, NodeKind.INSTANCE);
  }

  @Override
  public Graph facts() {
    Graph facts = read;
    if (facts == null) {
      Collected out = new Collected(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
      exports.forEach((file, text) -> new Workspace(file, out).read(text));
      facts = new Graph(out.nodes(), out.edges(), out.diagnostics());
      read = facts;
    }
    return facts;
  }

  @Override
  public Optional<CanonicalId> named(String word) {
    return facts().nodes().stream()
        .map(Node::id)
        .filter(id -> id.local().orElse("").endsWith(":" + word))
        .findFirst();
  }

  private final class Workspace {

    private final String file;
    private final Collected out;
    private final Map<String, CanonicalId> ids = new HashMap<>();
    private final Map<String, Node> held = new HashMap<>();
    private final List<Element> related = new ArrayList<>();

    Workspace(String file, Collected out) {
      this.file = file;
      this.out = out;
    }

    void read(String text) {
      try (JsonParser parser = mapper.createParser(text)) {
        parser.nextToken();
        Element workspace = Element.read(parser);
        Element model = workspace.list("model#").stream().findFirst().orElse(workspace);
        model.list("softwareSystems").forEach(this::system);
        model
            .list("deploymentNodes")
            .forEach(node -> deployment(node, node.scalar("environment").orElse(""), ""));
        related.forEach(this::relationships);
      } catch (JacksonException e) {
        out.diagnostics()
            .add(
                new Diagnostic(
                    "parse-error", e.getOriginalMessage(), List.of(new Span(file, 1, 1))));
      }
    }

    private void system(Element system) {
      String name = name(system);
      Node node = add(system, NodeKind.SYSTEM, name, Optional.empty());
      related.add(system);
      system.list("containers").forEach(container -> container(container, name, node));
    }

    private void container(Element container, String system, Node parent) {
      String path = system + "/" + name(container);
      Node node = add(container, NodeKind.CONTAINER, path, Optional.of(parent));
      related.add(container);
      container.list("components").forEach(component -> component(component, path, node));
    }

    private void component(Element component, String container, Node parent) {
      add(component, NodeKind.COMPONENT, container + "/" + name(component), Optional.of(parent));
      related.add(component);
    }

    private void deployment(Element node, String environment, String parent) {
      String path = parent.isEmpty() ? environment + "/" + name(node) : parent + "/" + name(node);
      node.list("containerInstances").forEach(instance -> instance(instance, path));
      node.list("children").forEach(child -> deployment(child, environment, path));
    }

    private void instance(Element instance, String path) {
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

    private Node add(Element element, NodeKind kind, String path, Optional<Node> parent) {
      CanonicalId id = CanonicalId.namespaced("", kind.label(), path);
      SortedMap<String, String> fields = new TreeMap<>();
      element.scalar(TECHNOLOGY).ifPresent(value -> fields.put(TECHNOLOGY, value));
      element.scalar(DESCRIPTION).ifPresent(value -> fields.put(DESCRIPTION, value));
      element.scalar(TAGS).ifPresent(value -> fields.put(TAGS, value));
      element.scalar(URL).ifPresent(value -> fields.put(URL, value));
      element.scalar(GROUP).ifPresent(value -> fields.put(GROUP, value));
      element.properties().forEach((key, value) -> fields.put(PROPERTY + key, value));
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
      parent.ifPresent(
          up -> out.edges().add(edge(id, EdgeKind.PART_OF, up.id(), span(element), "")));
      return node;
    }

    private void relationships(Element source) {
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
                relationship.scalar(DESCRIPTION).orElse(""));
        for (String attribute : List.of(TECHNOLOGY, TAGS)) {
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

    private static String name(Element element) {
      return element.scalar(NAME).orElse("");
    }
  }

  private record Collected(List<Node> nodes, List<Edge> edges, List<Diagnostic> diagnostics) {}
}
