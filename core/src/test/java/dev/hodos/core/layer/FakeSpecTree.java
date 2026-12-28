package dev.hodos.core.layer;

import dev.hodos.core.graph.Declarations;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.PageDeclarations;
import dev.hodos.core.port.PagedTree;
import dev.hodos.core.port.SpecPage;
import dev.hodos.core.tree.Comment;
import dev.hodos.core.tree.DocumentTree;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public record FakeSpecTree(
    Graph graph,
    Set<NodeKind> kinds,
    Map<String, DocumentTree> documents,
    Map<String, String> texts,
    Map<String, List<Comment>> notes)
    implements PagedTree {

  public FakeSpecTree(
      Graph graph,
      Set<NodeKind> kinds,
      Map<String, DocumentTree> documents,
      Map<String, String> texts) {
    this(graph, kinds, documents, texts, Map.of());
  }

  @Override
  public List<String> paths() {
    return pages();
  }

  @Override
  public String context() {
    return "";
  }

  @Override
  public PageDeclarations declared(String path) {
    return PageDeclarations.NONE;
  }

  @Override
  public SpecPage page(String path, Declarations declarations) {
    return page(path);
  }

  @Override
  public boolean holds(String path) {
    return texts.containsKey(path);
  }

  @Override
  public Optional<DocumentTree> document(String path) {
    return Optional.ofNullable(documents.get(path));
  }

  @Override
  public Optional<String> text(String path) {
    return Optional.ofNullable(texts.get(path));
  }

  @Override
  public List<Comment> comments(String path) {
    return notes.getOrDefault(path, List.of());
  }
}
