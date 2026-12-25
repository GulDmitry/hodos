package dev.hodos.core.change;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.EdgeKind;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * What touched files or symbols reach: each requirement naming, realized or tested by a symbol a
 * touched file declares or a touched name is, each capability whose {@code governs} glob matches a
 * touched path, and each node linking a touched page; sorted, each with its reason.
 */
public final class Impact {

  private static final String CODE = "code:";

  public List<Impacted> of(SpecTree tree, Collection<String> touched) {
    Set<String> named = Set.copyOf(touched);
    Map<CanonicalId, String> symbols =
        tree.graph().nodes().stream()
            .filter(node -> node.kind() == NodeKind.CODE_SYMBOL)
            .filter(node -> named.contains(node.span().file()) || named.contains(symbol(node.id())))
            .collect(
                Collectors.toMap(
                    Node::id, node -> symbol(node.id()), (one, _) -> one, TreeMap::new));
    return tree.graph().edges().stream()
        .filter(Edge::resolved)
        .flatMap(edge -> reached(edge, symbols, named))
        .distinct()
        .sorted()
        .toList();
  }

  private static Stream<Impacted> reached(
      Edge edge, Map<CanonicalId, String> symbols, Set<String> touched) {
    return switch (edge.kind()) {
      case MENTIONS ->
          Optional.ofNullable(symbols.get(edge.to()))
              .map(name -> new Impacted(edge.from(), "names `" + name + "`"))
              .stream();
      case REALIZES, TESTS ->
          Optional.ofNullable(symbols.get(edge.from()))
              .map(name ->
                  new Impacted(
                      edge.to(),
                      (edge.kind() == EdgeKind.TESTS ? "tested" : "realized")
                          + " by `"
                          + name
                          + "`"))
              .stream();
      case GOVERNS ->
          touched.stream()
              .filter(path ->
                  FileSystems.getDefault()
                      .getPathMatcher("glob:" + edge.reference())
                      .matches(Path.of(path)))
              .map(path ->
                  new Impacted(
                      edge.from(), "governs `" + edge.reference() + "`, matching `" + path + "`"));
      case LINKS ->
          touched.contains(edge.to().scope())
              ? Stream.of(new Impacted(edge.from(), "links `" + edge.to().scope() + "`"))
              : Stream.empty();
      default -> Stream.empty();
    };
  }

  private static String symbol(CanonicalId id) {
    String local = id.local().orElse("");
    return local.startsWith(CODE) ? local.substring(CODE.length()) : local;
  }
}
