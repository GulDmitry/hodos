package dev.hodos.core.port;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.tree.Comment;
import dev.hodos.core.tree.DocumentTree;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;

/** A tree passing every question to the tree it wraps; a subclass overrides what it changes. */
public abstract class ForwardingSpecTree implements SpecTree {

  private final SpecTree tree;

  protected ForwardingSpecTree(SpecTree tree) {
    this.tree = tree;
  }

  protected final SpecTree delegate() {
    return tree;
  }

  @Override
  public Graph graph() {
    return tree.graph();
  }

  @Override
  public List<String> pages() {
    return tree.pages();
  }

  @Override
  public SpecPage page(String path) {
    return tree.page(path);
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
  public SortedMap<String, String> aliases() {
    return tree.aliases();
  }

  @Override
  public List<Comment> comments(String path) {
    return tree.comments(path);
  }
}
