package dev.hodos.nav;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.port.RewritingSpecTree;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.Comment;
import dev.hodos.core.tree.DocumentTree;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

final class StoreSlice extends RewritingSpecTree {

  private final Predicate<String> holdsPath;

  StoreSlice(SpecTree whole, Predicate<String> holdsPath) {
    super(whole);
    this.holdsPath = holdsPath;
  }

  @Override
  protected Graph rewritten() {
    Graph whole = delegate().graph();
    List<Node> nodes =
        whole.nodes().stream().filter(node -> holdsPath.test(node.span().file())).toList();
    Set<CanonicalId> kept = nodes.stream().map(Node::id).collect(Collectors.toSet());
    return new Graph(
        nodes,
        whole.edges().stream().filter(edge -> kept.contains(edge.from())).toList(),
        List.of());
  }

  @Override
  public boolean holds(String path) {
    return holdsPath.test(path) && super.holds(path);
  }

  @Override
  public List<Comment> comments(String path) {
    return holdsPath.test(path) ? super.comments(path) : List.of();
  }

  @Override
  public Optional<DocumentTree> document(String path) {
    return holdsPath.test(path) ? super.document(path) : Optional.empty();
  }

  @Override
  public Optional<String> text(String path) {
    return holdsPath.test(path) ? super.text(path) : Optional.empty();
  }
}
