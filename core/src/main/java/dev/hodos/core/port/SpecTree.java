package dev.hodos.core.port;

import dev.hodos.core.graph.Graph;

/**
 * The graph a run reads, and what else the tree holds.
 *
 * <p>The graph holds one document node per page the tree reads, named by its path. Every path is
 * relative to the tree's root and uses {@code /}; one starting with {@code ../} names a file
 * outside it.
 */
public interface SpecTree {

  Graph graph();

  boolean holds(String path);
}
