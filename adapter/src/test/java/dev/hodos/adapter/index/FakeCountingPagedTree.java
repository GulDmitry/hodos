package dev.hodos.adapter.index;

import dev.hodos.core.graph.Declarations;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.PageDeclarations;
import dev.hodos.core.port.PagedTree;
import dev.hodos.core.port.SpecPage;
import dev.hodos.core.tree.DocumentTree;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** A paged tree that forwards to another and notes the page it was asked to compile. */
final class FakeCountingPagedTree implements PagedTree {

  private final PagedTree tree;
  private final List<String> compiled = new ArrayList<>();

  FakeCountingPagedTree(PagedTree tree) {
    this.tree = tree;
  }

  List<String> compiled() {
    return compiled.stream().sorted().toList();
  }

  @Override
  public Graph graph() {
    return tree.graph();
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
    return tree.document(path);
  }

  @Override
  public Optional<String> text(String path) {
    return tree.text(path);
  }

  @Override
  public List<String> paths() {
    return tree.paths();
  }

  @Override
  public String context() {
    return tree.context();
  }

  @Override
  public PageDeclarations declared(String path) {
    return tree.declared(path);
  }

  @Override
  public SpecPage page(String path, Declarations declarations) {
    compiled.add(path);
    return tree.page(path, declarations);
  }
}
