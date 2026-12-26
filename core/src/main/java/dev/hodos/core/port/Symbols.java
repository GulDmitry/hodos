package dev.hodos.core.port;

import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Span;
import java.util.List;
import java.util.Optional;

/**
 * The code a specification names, as one language reads it. A word the language does not take for a
 * symbol is never looked up; a symbol's declaration is the first type of that simple name a
 * configured source root declares, by path. A glob is matched against every file under the tree's
 * root, as a {@code /} path relative to it. A tree with no source root names no symbol. A symbol
 * {@code Type#member} names the members of that name its type declares. A symbol's text is what the
 * language prints for it, comments and formatting left out: a member's declarations, or a type's
 * signature and each of its members, sorted, so moving a member changes no text.
 */
public interface Symbols {

  boolean hasSourceRoot();

  boolean isSymbol(String word);

  Optional<Span> declaration(String symbol);

  Optional<String> text(String symbol);

  boolean matches(String glob);

  /** The code files the language could not parse, so declared no symbol; none by default. */
  default List<Diagnostic> unparsed() {
    return List.of();
  }
}
