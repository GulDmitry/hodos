package dev.hodos.core.graph;

import java.util.List;
import java.util.Optional;

/**
 * What a name resolves against: the declarations of a tree, asked by name and by scope, never
 * listed whole. The tree's own order holds for every answer.
 */
public interface Declarations {

  /** The declarations of a namespace and a name, nearest ties kept, in id then span order. */
  List<Declaration> named(String namespace, String name);

  Optional<Scope> scope(String id);

  /** The ids of the scopes an alias names. */
  List<String> aliased(String alias);

  /** Whether a node of this id is declared. */
  boolean declares(String id);
}
