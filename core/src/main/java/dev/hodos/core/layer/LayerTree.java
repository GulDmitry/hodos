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
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.Code;
import dev.hodos.core.tree.Comment;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.OwnCode;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class LayerTree implements SpecTree {

  private final SpecTree tree;
  private final List<LayerSource> layers;

  public LayerTree(SpecTree tree, List<LayerSource> layers) {
    this.tree = tree;
    this.layers = List.copyOf(layers);
  }

  @Override
  public Graph graph() {
    Graph graph = tree.graph();
    List<LayerSource> configured =
        layers.stream().filter(layer -> !layer.kinds().isEmpty()).toList();
    List<Graph> facts = configured.stream().map(LayerSource::facts).toList();
    facts.stream()
        .flatMap(each -> each.diagnostics().stream())
        .filter(diagnostic -> !Diagnostic.UNPARSED_SOURCE.equals(diagnostic.code()))
        .findFirst()
        .ifPresent(LayerTree::stop);
    Set<CanonicalId> held =
        facts.stream()
            .flatMap(each -> each.nodes().stream())
            .map(Node::id)
            .collect(Collectors.toSet());
    List<Node> nodes = graph.nodes();
    List<Edge> specifies =
        nodes.stream()
            .filter(node -> node.kind() == NodeKind.REQUIREMENT)
            .flatMap(requirement ->
                Stream.concat(Stream.of(requirement), scenarios(requirement, nodes))
                    .flatMap(node -> OwnCode.of(node, nodes, tree::document))
                    .flatMap(code ->
                        configured.stream()
                            .flatMap(layer -> layer.named(code.text()).stream())
                            .map(id -> specifies(requirement, code, id, held.contains(id)))))
            .distinct()
            .toList();
    return new GraphBuilder()
        .add(
            new Fragment(
                Stream.concat(nodes.stream(), facts.stream().flatMap(each -> each.nodes().stream()))
                    .toList(),
                Stream.of(
                        graph.edges().stream(),
                        facts.stream().flatMap(each -> each.edges().stream()),
                        specifies.stream())
                    .flatMap(Function.identity())
                    .toList(),
                Stream.concat(
                        graph.diagnostics().stream(),
                        layers.stream()
                            .flatMap(layer -> layer.facts().diagnostics().stream())
                            .filter(
                                diagnostic -> Diagnostic.UNPARSED_SOURCE.equals(diagnostic.code()))
                            .distinct())
                    .toList()))
        .build();
  }

  @Override
  public boolean holds(String path) {
    return tree.holds(path);
  }

  @Override
  public Set<NodeKind> kinds() {
    Set<NodeKind> kinds = EnumSet.noneOf(NodeKind.class);
    kinds.addAll(tree.kinds());
    layers.forEach(layer -> kinds.addAll(layer.kinds()));
    return Set.copyOf(kinds);
  }

  @Override
  public Optional<DocumentTree> document(String path) {
    return tree.document(path);
  }

  @Override
  public Optional<String> text(String path) {
    return tree.text(path);
  }

  private static Stream<Node> scenarios(Node requirement, List<Node> nodes) {
    Span outer = requirement.span();
    return nodes.stream()
        .filter(node -> node.kind() == NodeKind.SCENARIO)
        .filter(node -> node.span().file().equals(outer.file()))
        .filter(node ->
            outer.firstLine() <= node.span().firstLine()
                && node.span().lastLine() <= outer.lastLine());
  }

  private static Edge specifies(Node requirement, Code code, CanonicalId id, boolean resolved) {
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

  @Override
  public SortedMap<String, String> aliases() {
    return tree.aliases();
  }

  @Override
  public List<Comment> comments(String path) {
    return tree.comments(path);
  }
}
