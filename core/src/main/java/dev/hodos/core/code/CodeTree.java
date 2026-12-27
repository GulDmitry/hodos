package dev.hodos.core.code;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.port.RewritingSpecTree;
import dev.hodos.core.port.SpecTree;
import java.util.EnumSet;
import java.util.Set;

public final class CodeTree extends RewritingSpecTree {

  private final CodeFacts facts;

  public CodeTree(SpecTree tree, CodeFacts facts) {
    super(tree);
    this.facts = facts;
  }

  @Override
  protected Graph rewritten() {
    return facts.coded(delegate().graph(), this::document);
  }

  @Override
  public Set<NodeKind> kinds() {
    Set<NodeKind> kinds = EnumSet.noneOf(NodeKind.class);
    kinds.addAll(facts.kinds());
    kinds.addAll(super.kinds());
    return Set.copyOf(kinds);
  }
}
