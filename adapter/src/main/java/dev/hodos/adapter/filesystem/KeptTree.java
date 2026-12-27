package dev.hodos.adapter.filesystem;

import dev.hodos.adapter.markdown.Comments;
import dev.hodos.core.port.RewritingSpecTree;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.Comment;
import dev.hodos.core.tree.DocumentTree;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class KeptTree extends RewritingSpecTree {

  private final Comments comments = new Comments();
  private final Map<String, Optional<DocumentTree>> documents = new ConcurrentHashMap<>();

  public KeptTree(SpecTree tree) {
    super(tree);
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
