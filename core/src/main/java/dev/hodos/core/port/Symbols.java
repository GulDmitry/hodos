package dev.hodos.core.port;

/**
 * The code a specification names, as one language reads it. A word the language does not take for a
 * symbol is never looked up; a symbol is declared when a configured source root declares a type of
 * that simple name. A glob is matched against every file under the tree's root, as a {@code /} path
 * relative to it.
 */
public interface Symbols {

  boolean isSymbol(String word);

  boolean declares(String symbol);

  boolean matches(String glob);
}
