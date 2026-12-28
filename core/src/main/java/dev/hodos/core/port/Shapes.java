package dev.hodos.core.port;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Graph;
import java.util.List;

/**
 * A team's own rules over the graph, each a shape in the notation its runner reads. A rule file
 * that does not parse stops the run naming the file. A violation names the node it holds for, or
 * the value as written when that is no node of the graph.
 */
@FunctionalInterface
public interface Shapes {

  List<Violation> violations(Graph graph);

  /** One node, or one value as written, breaking one shape of one rule file. */
  record Violation(CanonicalId node, String shape, String file, String message) {}
}
