package dev.hodos.core.code;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.SpecTree;
import dev.hodos.core.tree.Comment;
import dev.hodos.core.tree.DocumentTree;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;

public final class CodeTree implements SpecTree {

  private final SpecTree tree;
  private final CodeFacts facts;

  public CodeTree(SpecTree tree, CodeFacts facts) {
    this.tree = tree;
    this.facts = facts;
  }

  @Override
  public Graph graph() {
    return facts.coded(tree.graph(), tree::document);
  }

  @Override
  public boolean holds(String path) {
    return tree.holds(path);
  }

  @Override
  public Set<NodeKind> kinds() {
    Set<NodeKind> kinds = EnumSet.noneOf(NodeKind.class);
    kinds.addAll(facts.kinds());
    kinds.addAll(tree.kinds());
    return Set.copyOf(kinds);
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
