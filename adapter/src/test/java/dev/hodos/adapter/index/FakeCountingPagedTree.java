package dev.hodos.adapter.index;

import dev.hodos.core.graph.Declarations;
import dev.hodos.core.graph.PageDeclarations;
import dev.hodos.core.port.ForwardingSpecTree;
import dev.hodos.core.port.PagedTree;
import dev.hodos.core.port.SpecPage;
import java.util.ArrayList;
import java.util.List;

/** A paged tree that forwards to another and notes the page it was asked to compile. */
final class FakeCountingPagedTree extends ForwardingSpecTree implements PagedTree {

  private final PagedTree tree;
  private final List<String> compiled = new ArrayList<>();

  FakeCountingPagedTree(PagedTree tree) {
    super(tree);
    this.tree = tree;
  }

  List<String> compiled() {
    return compiled.stream().sorted().toList();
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
