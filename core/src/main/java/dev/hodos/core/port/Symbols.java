package dev.hodos.core.port;

import dev.hodos.core.graph.Span;
import java.util.Optional;

/**
 * The code a specification names, as one language reads it. A word the language does not take for a
 * symbol is never looked up; a symbol's declaration is the first type of that simple name a
 * configured source root declares, by path. A glob is matched against every file under the tree's
 * root, as a {@code /} path relative to it.
 */
public interface Symbols {

  boolean isSymbol(String word);

  Optional<Span> declaration(String symbol);

  boolean matches(String glob);
}
