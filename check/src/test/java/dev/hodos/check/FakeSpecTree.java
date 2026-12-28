package dev.hodos.check;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.Comment;
import dev.hodos.core.tree.DocumentTree;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

record FakeSpecTree(
    Graph graph,
    Set<String> otherFiles,
    Set<NodeKind> kinds,
    Map<String, DocumentTree> documents,
    Map<String, String> texts,
    Map<String, List<Comment>> pageComments)
    implements SpecTree {

  FakeSpecTree(
      Graph graph,
      Set<String> otherFiles,
      Set<NodeKind> kinds,
      Map<String, DocumentTree> documents,
      Map<String, String> texts) {
    this(graph, otherFiles, kinds, documents, texts, Map.of());
  }

  FakeSpecTree(Graph graph, Set<String> otherFiles) {
    this(
        graph,
        otherFiles,
        Set.of(NodeKind.DOCUMENT, NodeKind.SECTION),
        Map.of(),
        Map.of(),
        Map.of());
  }

  @Override
  public boolean holds(String path) {
    return otherFiles.contains(path);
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
    return pageComments.getOrDefault(path, List.of());
  }
}
