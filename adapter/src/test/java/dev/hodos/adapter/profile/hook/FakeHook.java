package dev.hodos.adapter.profile.hook;

import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.tree.DocumentTree;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public final class FakeHook implements Hook {

  @Override
  public String name() {
    return "fake-drop";
  }

  @Override
  public Set<NodeKind> kinds() {
    return EnumSet.of(NodeKind.TERM);
  }

  @Override
  public Fragment apply(DocumentTree tree, String role, List<Node> nodes) {
    return new Fragment(List.of(), List.of(), List.of());
  }
}
