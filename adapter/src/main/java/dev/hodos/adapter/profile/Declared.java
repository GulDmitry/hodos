package dev.hodos.adapter.profile;

import dev.hodos.core.graph.Declaration;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.Scope;
import java.util.List;

record Declared(
    Roled file,
    List<Scope> chain,
    List<Node> nodes,
    List<Declaration> declarations,
    Fragment hooked,
    Ruled ruled) {

  Declared {
    chain = List.copyOf(chain);
    nodes = List.copyOf(nodes);
    declarations = List.copyOf(declarations);
  }
}
