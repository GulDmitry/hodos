package dev.hodos.core.layer;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.GraphBuilder;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.LayerSource;
import dev.hodos.core.port.PagedRewritingTree;
import dev.hodos.core.port.PagedTree;
import dev.hodos.core.tree.Code;
import dev.hodos.core.tree.OwnCode;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class LayerTree extends PagedRewritingTree {

  private final List<LayerSource> layers;
  private final Map<String, Set<CanonicalId>> held = new ConcurrentHashMap<>();

  public LayerTree(PagedTree tree, List<LayerSource> layers) {
    super(tree);
    this.layers = List.copyOf(layers);
  }

  @Override
  protected Graph rewritten() {
    Graph graph = delegate().graph();
    Fragment facts = kept();
    return new GraphBuilder()
        .add(
            new Fragment(
                Stream.concat(graph.nodes().stream(), facts.nodes().stream()).toList(),
                Stream.of(graph.edges(), facts.edges(), specifies(graph.nodes()))
                    .flatMap(List::stream)
                    .toList(),
                Stream.concat(graph.diagnostics().stream(), facts.diagnostics().stream()).toList()))
        .build();
  }

  /**
   * The facts of every layer, kept whole: each layer reads its own artefacts, never a spec page. A
   * node that two layers, or a layer and a page, give one id is told apart only by the whole graph.
   */
  @Override
  protected Fragment besides() {
    List<Graph> facts = configured().stream().map(LayerSource::facts).toList();
    facts.stream()
        .flatMap(each -> each.diagnostics().stream())
        .filter(diagnostic -> !Diagnostic.UNPARSED_SOURCE.equals(diagnostic.code()))
        .findFirst()
        .ifPresent(LayerTree::stop);
    Graph built =
        new GraphBuilder()
            .add(
                new Fragment(
                    facts.stream().flatMap(each -> each.nodes().stream()).toList(),
                    facts.stream().flatMap(each -> each.edges().stream()).toList(),
                    layers.stream()
                        .flatMap(layer -> layer.facts().diagnostics().stream())
                        .filter(diagnostic -> Diagnostic.UNPARSED_SOURCE.equals(diagnostic.code()))
                        .distinct()
                        .toList()))
            .build();
    return new Fragment(built.nodes(), built.edges(), built.diagnostics());
  }

  /** The edges a requirement and its scenarios give to the layers' nodes, from one page alone. */
  @Override
  protected Fragment onPage(List<Node> nodes) {
    return new Fragment(List.of(), specifies(nodes), List.of());
  }

  private Set<CanonicalId> held() {
    return held.computeIfAbsent(
        "", _ -> kept().nodes().stream().map(Node::id).collect(Collectors.toSet()));
  }

  private List<LayerSource> configured() {
    return layers.stream().filter(layer -> !layer.kinds().isEmpty()).toList();
  }

  private List<Edge> specifies(List<Node> nodes) {
    Set<CanonicalId> ids = held();
    List<LayerSource> configured = configured();
    Map<String, List<Node>> byFile = OwnCode.byFile(nodes);
    return nodes.stream()
        .filter(node -> node.kind() == NodeKind.REQUIREMENT)
        .flatMap(requirement ->
            Stream.concat(
                    Stream.of(requirement),
                    scenarios(
                        requirement, byFile.getOrDefault(requirement.span().file(), List.of())))
                .flatMap(node -> OwnCode.of(node, byFile, delegate()::document))
                .flatMap(code ->
                    configured.stream()
                        .flatMap(layer -> layer.named(code.text()).stream())
                        .map(id -> specifiesEdge(requirement, code, id, ids.contains(id)))))
        .distinct()
        .toList();
  }

  @Override
  public Set<NodeKind> kinds() {
    Set<NodeKind> kinds = EnumSet.noneOf(NodeKind.class);
    kinds.addAll(delegate().kinds());
    layers.forEach(layer -> kinds.addAll(layer.kinds()));
    return Set.copyOf(kinds);
  }

  private static Stream<Node> scenarios(Node requirement, List<Node> inFile) {
    Span outer = requirement.span();
    return inFile.stream()
        .filter(node -> node.kind() == NodeKind.SCENARIO)
        .filter(node ->
            outer.firstLine() <= node.span().firstLine()
                && node.span().lastLine() <= outer.lastLine());
  }

  private static Edge specifiesEdge(Node requirement, Code code, CanonicalId id, boolean resolved) {
    return new Edge(
        requirement.id(),
        EdgeKind.SPECIFIES,
        id,
        code.span(),
        code.text(),
        code.text(),
        resolved,
        Collections.emptySortedMap());
  }

  private static void stop(Diagnostic diagnostic) {
    Span span = diagnostic.spans().getFirst();
    throw new ConfigurationException(
        span.file() + ":" + span.firstLine() + ": does not parse: " + diagnostic.subject());
  }
}
