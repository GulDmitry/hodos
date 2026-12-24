package dev.hodos.core.advise;

import dev.hodos.core.model.Finding;
import dev.hodos.core.port.SpecTree;
import java.util.List;

/**
 * One kind of restructuring advice, derived from a tree and the findings its gates gave: no
 * recommendation means the tree gives this kind nothing to change. It reads, never writes, and
 * calls no model.
 */
@FunctionalInterface
public interface Recommender {

  List<Recommendation> recommend(SpecTree tree, List<Finding> findings);
}
