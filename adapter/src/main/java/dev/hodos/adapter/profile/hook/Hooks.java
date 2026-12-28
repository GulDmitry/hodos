package dev.hodos.adapter.profile.hook;

import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Edge;
import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Node;
import dev.hodos.core.tree.DocumentTree;
import java.util.ArrayList;
import java.util.List;

public final class Hooks {

  private final List<Hook> listed;

  public Hooks(List<Hook> listed) {
    this.listed = List.copyOf(listed);
  }

  public Fragment applied(DocumentTree tree, String role, List<Node> built) {
    List<Node> nodes = built;
    List<Edge> edges = new ArrayList<>();
    List<Diagnostic> diagnostics = new ArrayList<>();
    for (Hook hook : listed) {
      Fragment hooked = hook.apply(tree, role, nodes);
      nodes = hooked.nodes();
      edges.addAll(hooked.edges());
      diagnostics.addAll(hooked.diagnostics());
    }
    return new Fragment(nodes, edges, diagnostics);
  }
}
