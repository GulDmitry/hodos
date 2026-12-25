package dev.hodos.core.org.render;

import dev.hodos.core.graph.Fragment;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.org.Calls;

/** The edges between containers that the calls and queues of the mounted code give. */
public final class CallEdges {

  private CallEdges() {}

  public static Fragment of(Graph graph) {
    return Calls.join(graph.edges(), Surfaces.of(graph, new Homes(graph)));
  }
}
