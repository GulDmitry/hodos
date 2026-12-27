package dev.hodos.adapter.structurizr;

import dev.hodos.adapter.yaml.YamlMappers;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.LayerSource;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import org.jspecify.annotations.Nullable;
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
      exports.forEach((file, text) -> new WorkspaceExport(mapper, file, out).read(text));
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
}
