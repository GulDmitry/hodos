package dev.hodos.core.port;

import java.util.Optional;

/**
 * The version history of a tree. Given a path relative to the tree's root, it names the first
 * commit holding the path and that commit's parent; empty when no commit holds the path.
 */
@FunctionalInterface
public interface History {

  Optional<Introduced> first(String path);
}
