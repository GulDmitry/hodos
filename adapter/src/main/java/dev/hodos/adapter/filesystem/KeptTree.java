package dev.hodos.adapter.filesystem;

import dev.hodos.adapter.markdown.Comments;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.Comment;
import dev.hodos.core.tree.DocumentTree;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.concurrent.ConcurrentHashMap;
import org.jspecify.annotations.Nullable;

public final class KeptTree implements SpecTree {

  private final SpecTree tree;
  private final Comments comments = new Comments();
  private final Map<String, Optional<DocumentTree>> documents = new ConcurrentHashMap<>();
  private @Nullable Graph graph;

  public KeptTree(SpecTree tree) {
    this.tree = tree;
  }

  @Override
  public Graph graph() {
    Graph built = graph;
    if (built == null) {
      built = tree.graph();
      graph = built;
    }
    return built;
  }

  @Override
  public boolean holds(String path) {
    return tree.holds(path);
  }

  @Override
  public Set<NodeKind> kinds() {
    return tree.kinds();
  }

  @Override
  public Optional<DocumentTree> document(String path) {
    return documents.computeIfAbsent(path, tree::document);
  }

  @Override
  public Optional<String> text(String path) {
    return tree.text(path);
  }

  @Override
  public SortedMap<String, String> aliases() {
    return tree.aliases();
  }

  @Override
  public List<Comment> comments(String path) {
    return text(path)
        .filter(_ -> path.endsWith(".md"))
        .map(written -> comments.of(path, written))
        .orElse(List.of());
  }
}
