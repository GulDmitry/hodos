package dev.hodos.core.code;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.SourceCode;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.Symbols;
import dev.hodos.core.tree.Code;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.Prose;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class CodeFacts {

  private static final String LAYER = "code";

  private final Symbols symbols;
  private final SourceCode code;

  public CodeFacts(Symbols symbols, SourceCode code) {
    this.symbols = symbols;
    this.code = code;
  }

  public Set<NodeKind> kinds() {
    return symbols.hasSourceRoot() ? Set.of(NodeKind.CODE_SYMBOL) : Set.of();
  }

  public Graph coded(Graph graph, Function<String, Optional<DocumentTree>> documents) {
    List<Node> nodes = graph.nodes();
    boolean coded = symbols.hasSourceRoot();
    List<Edge> mentions =
        nodes.stream()
            .filter(_ -> coded)
            .filter(node -> node.kind() == NodeKind.REQUIREMENT)
            .flatMap(requirement ->
                named(requirement, nested(nodes, requirement), documents)
                    .map(each -> mention(requirement, each)))
            .distinct()
            .toList();
    Stream<Node> declared =
        mentions.stream()
            .map(Edge::reference)
            .distinct()
            .flatMap(word ->
                symbols.declaration(word).stream()
                    .map(span -> new Node(id(LAYER, word), NodeKind.CODE_SYMBOL, LAYER, span)));
    return new Graph(
        Stream.concat(nodes.stream(), declared).toList(),
        Stream.of(graph.edges(), mentions, governs(nodes)).flatMap(List::stream).toList(),
        graph.diagnostics());
  }

  private Stream<Code> named(
      Node requirement, List<Span> nested, Function<String, Optional<DocumentTree>> documents) {
    Span span = requirement.span();
    return documents.apply(span.file()).stream()
        .flatMap(Prose::of)
        .flatMap(List::stream)
        .flatMap(inline -> inline instanceof Code each ? Stream.of(each) : Stream.empty())
        .filter(each -> contains(span, each.span()))
        .filter(each -> nested.stream().noneMatch(inner -> contains(inner, each.span())))
        .filter(each -> symbols.isSymbol(each.text()))
        .filter(each -> !code.exempt().containsKey(each.text()));
  }

  private Edge mention(Node requirement, Code named) {
    return new Edge(
        requirement.id(),
        EdgeKind.MENTIONS,
        id(LAYER, named.text()),
        named.span(),
        named.text(),
        named.text(),
        symbols.declaration(named.text()).isPresent(),
        Collections.emptySortedMap());
  }

  private List<Edge> governs(List<Node> nodes) {
    Map<String, Node> capabilities =
        nodes.stream()
            .filter(node -> node.kind() == NodeKind.CAPABILITY)
            .collect(
                Collectors.toMap(
                    capability ->
                        capability
                            .id()
                            .local()
                            .orElse(capability.id().value())
                            .replaceFirst("^[^:]*:", ""),
                    Function.identity(),
                    (one, _) -> one,
                    TreeMap::new));
    return code.governs().entrySet().stream()
        .flatMap(entry ->
            governs(
                Optional.ofNullable(capabilities.get(entry.getKey()))
                    .orElseThrow(() -> unknown(entry.getKey(), capabilities.keySet())),
                entry.getValue()))
        .toList();
  }

  private Stream<Edge> governs(Node capability, List<String> globs) {
    return globs.stream()
        .map(glob ->
            new Edge(
                capability.id(),
                EdgeKind.GOVERNS,
                id("glob", glob),
                capability.span(),
                glob,
                glob,
                symbols.matches(glob),
                Collections.emptySortedMap()));
  }

  private static ConfigurationException unknown(String key, Set<String> capabilities) {
    return new ConfigurationException(
        "hodos.yml: key `code.governs."
            + key
            + "` names no capability; the capabilities are: "
            + (capabilities.isEmpty() ? "none" : String.join(", ", capabilities)));
  }

  private static List<Span> nested(List<Node> nodes, Node requirement) {
    Span outer = requirement.span();
    return nodes.stream()
        .filter(node -> !node.equals(requirement))
        .map(Node::span)
        .filter(span -> span.file().equals(outer.file()) && contains(outer, span))
        .toList();
  }

  private static boolean contains(Span outer, Span inner) {
    return outer.firstLine() <= inner.firstLine() && inner.lastLine() <= outer.lastLine();
  }

  private static CanonicalId id(String namespace, String name) {
    return CanonicalId.namespaced("", namespace, name);
  }
}
