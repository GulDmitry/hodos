package dev.hodos.core.layer;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.LayerSource;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * A layer that read one mount, its fact ids carrying the mount after the layer: {@code
 * operation:spring:shop/GET /health}. A word names its fact whole or with the mount as a prefix,
 * one slash between; a word no fact of the mount holds names the id without a mount, one for every
 * mount.
 */
public final class MountedLayer implements LayerSource {

  private final String mount;
  private final LayerSource layer;
  private final Set<CanonicalId> held;
  private final Graph facts;

  public MountedLayer(String mount, LayerSource layer) {
    this.mount = mount;
    this.layer = layer;
    held = layer.facts().nodes().stream().map(Node::id).collect(Collectors.toSet());
    List<Node> nodes =
        layer.facts().nodes().stream()
            .map(node ->
                new Node(carry(node.id()), node.kind(), node.layer(), node.span(), node.fields()))
            .toList();
    List<Edge> edges =
        layer.facts().edges().stream()
            .map(edge ->
                new Edge(
                    held.contains(edge.from()) ? carry(edge.from()) : edge.from(),
                    edge.kind(),
                    held.contains(edge.to()) ? carry(edge.to()) : edge.to(),
                    edge.span(),
                    edge.reference(),
                    edge.text(),
                    edge.resolved(),
                    edge.attributes()))
            .toList();
    facts = new Graph(nodes, edges, layer.facts().diagnostics());
  }

  @Override
  public Set<NodeKind> kinds() {
    return layer.kinds();
  }

  @Override
  public Graph facts() {
    return facts;
  }

  @Override
  public Optional<CanonicalId> named(String word) {
    Optional<CanonicalId> whole = layer.named(word);
    if (whole.isEmpty() && word.startsWith(mount + "/")) {
      String rest = word.substring(mount.length() + 1);
      whole = layer.named(rest).or(() -> layer.named("/" + rest));
    }
    return whole.map(id -> held.contains(id) ? carry(id) : id);
  }

  private CanonicalId carry(CanonicalId id) {
    String local = id.local().orElseThrow();
    int layerEnd = local.indexOf(':', local.indexOf(':') + 1);
    String word = local.substring(layerEnd + 1);
    return CanonicalId.declared(
        id.scope(),
        local.substring(0, layerEnd + 1) + mount + (word.startsWith("/") ? "" : "/") + word);
  }
}
