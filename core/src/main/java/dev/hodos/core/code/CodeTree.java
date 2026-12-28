package dev.hodos.core.code;

import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.PagedRewritingTree;
import dev.hodos.core.port.PagedTree;
import java.util.EnumSet;
import java.util.Set;

public final class CodeTree extends PagedRewritingTree {

  private final CodeFacts facts;

  public CodeTree(PagedTree tree, CodeFacts facts) {
    super(tree);
    this.facts = facts;
  }

  @Override
  protected Graph rewritten() {
    return facts.coded(delegate().graph(), this::document);
  }

  /**
   * Every mention, symbol and glob edge is kept whole: a symbol node sits in the file that declares
   * it and exists once any page names it, which only the whole graph tells.
   */
  @Override
  protected Fragment besides() {
    return facts.adds() ? facts.added(delegate().graph(), this::document) : Fragment.EMPTY;
  }

  @Override
  public Set<NodeKind> kinds() {
    Set<NodeKind> kinds = EnumSet.noneOf(NodeKind.class);
    kinds.addAll(facts.kinds());
    kinds.addAll(super.kinds());
    return Set.copyOf(kinds);
  }
}
