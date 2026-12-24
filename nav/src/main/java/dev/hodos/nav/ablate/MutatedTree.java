package dev.hodos.nav.ablate;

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

public record MutatedTree(
    SpecTree clean,
    Graph graph,
    Map<String, String> texts,
    Map<String, DocumentTree> documents,
    int injected)
    implements SpecTree {

  public MutatedTree {
    texts = Map.copyOf(texts);
    documents = Map.copyOf(documents);
  }

  @Override
  public boolean holds(String path) {
    return texts.containsKey(path) || clean.holds(path);
  }

  @Override
  public Set<NodeKind> kinds() {
    return clean.kinds();
  }

  @Override
  public Optional<DocumentTree> document(String path) {
    return texts.containsKey(path)
        ? Optional.ofNullable(documents.get(path))
        : clean.document(path);
  }

  @Override
  public Optional<String> text(String path) {
    return Optional.ofNullable(texts.get(path)).or(() -> clean.text(path));
  }

  @Override
  public SortedMap<String, String> aliases() {
    return clean.aliases();
  }

  @Override
  public List<Comment> comments(String path) {
    return clean.comments(path);
  }
}
