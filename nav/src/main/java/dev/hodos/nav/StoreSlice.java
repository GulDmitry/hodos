package dev.hodos.nav;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.Comment;
import dev.hodos.core.tree.DocumentTree;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;

record StoreSlice(SpecTree whole, Predicate<String> holdsPath) implements SpecTree {

  @Override
  public Graph graph() {
    List<Node> nodes =
        whole.graph().nodes().stream().filter(node -> holdsPath.test(node.span().file())).toList();
    Set<CanonicalId> kept = nodes.stream().map(Node::id).collect(Collectors.toSet());
    return new Graph(
        nodes,
        whole.graph().edges().stream().filter(edge -> kept.contains(edge.from())).toList(),
        List.of());
  }

  @Override
  public boolean holds(String path) {
    return holdsPath.test(path) && whole.holds(path);
  }

  @Override
  public SortedMap<String, String> aliases() {
    return whole.aliases();
  }

  @Override
  public List<Comment> comments(String path) {
    return holdsPath.test(path) ? whole.comments(path) : List.of();
  }

  @Override
  public Set<NodeKind> kinds() {
    return whole.kinds();
  }

  @Override
  public Optional<DocumentTree> document(String path) {
    return holdsPath.test(path) ? whole.document(path) : Optional.empty();
  }

  @Override
  public Optional<String> text(String path) {
    return holdsPath.test(path) ? whole.text(path) : Optional.empty();
  }
}
