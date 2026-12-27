package dev.hodos.core.graph;

import java.util.Collections;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;

/** What one page declares for a lookup: its scopes, its declarations and the ids of its nodes. */
public record PageDeclarations(
    List<Scope> scopes, List<Declaration> declarations, SortedSet<String> ids) {

  public static final PageDeclarations NONE =
      new PageDeclarations(List.of(), List.of(), new TreeSet<>());

  public PageDeclarations {
    scopes = List.copyOf(scopes);
    declarations = List.copyOf(declarations);
    ids = Collections.unmodifiableSortedSet(new TreeSet<>(ids));
  }
}
