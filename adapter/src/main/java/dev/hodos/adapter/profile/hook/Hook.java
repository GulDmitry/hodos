package dev.hodos.adapter.profile.hook;

import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.tree.DocumentTree;
import java.util.List;
import java.util.Set;

public interface Hook {

  String name();

  Set<NodeKind> kinds();

  Fragment apply(DocumentTree tree, String role, List<Node> nodes);
}
