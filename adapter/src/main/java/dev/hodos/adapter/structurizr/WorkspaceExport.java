package dev.hodos.adapter.structurizr;

import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.dataformat.yaml.YAMLMapper;

final class WorkspaceExport {

  private final YAMLMapper mapper;
  private final String file;
  private final Collected out;
  private final ExportFacts facts;
  private final List<Element> related = new ArrayList<>();

  WorkspaceExport(YAMLMapper mapper, String file, Collected out) {
    this.mapper = mapper;
    this.file = file;
    this.out = out;
    this.facts = new ExportFacts(file, out);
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
      related.forEach(facts::relationships);
    } catch (JacksonException e) {
      out.diagnostics()
          .add(
              new Diagnostic("parse-error", e.getOriginalMessage(), List.of(new Span(file, 1, 1))));
    }
  }

  private void system(Element system) {
    String name = ExportFacts.name(system);
    Node node = facts.add(system, NodeKind.SYSTEM, name, Optional.empty());
    related.add(system);
    system.list("containers").forEach(container -> container(container, name, node));
  }

  private void container(Element container, String system, Node parent) {
    String path = system + "/" + ExportFacts.name(container);
    Node node = facts.add(container, NodeKind.CONTAINER, path, Optional.of(parent));
    related.add(container);
    container.list("components").forEach(component -> component(component, path, node));
  }

  private void component(Element component, String container, Node parent) {
    facts.add(
        component,
        NodeKind.COMPONENT,
        container + "/" + ExportFacts.name(component),
        Optional.of(parent));
    related.add(component);
  }

  private void deployment(Element node, String environment, String parent) {
    String path =
        parent.isEmpty()
            ? environment + "/" + ExportFacts.name(node)
            : parent + "/" + ExportFacts.name(node);
    node.list("containerInstances").forEach(instance -> facts.instance(instance, path));
    node.list("children").forEach(child -> deployment(child, environment, path));
  }
}
