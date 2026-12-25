package dev.hodos.core.code;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.SourceCode;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SourceMentions;
import dev.hodos.core.port.SourceMentions.SourceMention;
import dev.hodos.core.port.Symbols;
import dev.hodos.core.tree.Code;
import dev.hodos.core.tree.DocumentTree;
import dev.hodos.core.tree.OwnCode;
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
  private final SourceMentions mentions;

  public CodeFacts(Symbols symbols, SourceCode code, SourceMentions mentions) {
    this.symbols = symbols;
    this.code = code;
    this.mentions = mentions;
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
                named(requirement, nodes, documents).map(each -> mention(requirement, each)))
            .distinct()
            .toList();
    Stream<Node> declared =
        mentions.stream()
            .map(Edge::reference)
            .distinct()
            .flatMap(word ->
                symbols.declaration(word).stream()
                    .map(span -> new Node(id(LAYER, word), NodeKind.CODE_SYMBOL, LAYER, span)));
    List<SourceMention> found = this.mentions.found();
    Stream<Node> holders =
        found.stream()
            .map(each ->
                new Node(
                    id(LAYER, each.type()),
                    NodeKind.CODE_SYMBOL,
                    LAYER,
                    symbols.declaration(each.type()).orElse(each.span())));
    List<Node> all =
        Stream.concat(
                nodes.stream(),
                Stream.concat(declared, holders)
                    .collect(
                        Collectors.toMap(
                            Node::id, Function.identity(), (one, _) -> one, TreeMap::new))
                    .values()
                    .stream())
            .toList();
    List<Edge> realizes = found.stream().map(each -> realizes(each, nodes)).distinct().toList();
    return new Graph(
        all,
        Stream.of(graph.edges(), mentions, governs(nodes), realizes).flatMap(List::stream).toList(),
        graph.diagnostics());
  }

  private static Edge realizes(SourceMention found, List<Node> nodes) {
    String local = found.namespace().isEmpty() ? found.id() : found.namespace() + ":" + found.id();
    List<Node> declaring =
        nodes.stream()
            .filter(node -> node.kind() != NodeKind.DOCUMENT)
            .filter(node ->
                node.id()
                    .local()
                    .filter(each ->
                        each.equals(local)
                            || (found.namespace().isEmpty() && each.endsWith(":" + local)))
                    .isPresent())
            .toList();
    return new Edge(
        id(LAYER, found.type()),
        EdgeKind.REALIZES,
        declaring.size() == 1 ? declaring.getFirst().id() : id("id", local),
        found.span(),
        found.id(),
        found.id(),
        declaring.size() == 1,
        Collections.emptySortedMap());
  }

  private Stream<Code> named(
      Node requirement, List<Node> nodes, Function<String, Optional<DocumentTree>> documents) {
    return OwnCode.of(requirement, nodes, documents)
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

  private static CanonicalId id(String namespace, String name) {
    return CanonicalId.namespaced("", namespace, name);
  }
}
