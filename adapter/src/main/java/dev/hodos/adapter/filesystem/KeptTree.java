package dev.hodos.adapter.filesystem;

import dev.hodos.adapter.markdown.Comments;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.port.ForwardingSpecTree;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.Comment;
import dev.hodos.core.tree.DocumentTree;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.jspecify.annotations.Nullable;

public final class KeptTree extends ForwardingSpecTree {

  private final Comments comments = new Comments();
  private final Map<String, Optional<DocumentTree>> documents = new ConcurrentHashMap<>();
  private @Nullable Graph graph;

  public KeptTree(SpecTree tree) {
    super(tree);
  }

  @Override
  public Graph graph() {
    Graph built = graph;
    if (built == null) {
      built = super.graph();
      graph = built;
    }
    return built;
  }

  @Override
  public Optional<DocumentTree> document(String path) {
    return documents.computeIfAbsent(path, super::document);
  }

  @Override
  public List<Comment> comments(String path) {
    return text(path)
        .filter(_ -> path.endsWith(".md"))
        .map(written -> comments.of(path, written))
        .orElse(List.of());
  }
}
