package dev.hodos.core.index;

import java.util.List;
import java.util.Locale;

public enum Verb {
  ROUTE(
      "Ranks the capabilities a task touches: governs globs matching a path it names first, then"
          + " search over its words.",
      "task"),
  SEARCH(
      "Ranks the tree's nodes by BM25 over the query's words, one line per node.", "query", "kind"),
  OPEN("Prints one node's own source text as written: a requirement with its scenarios.", "id"),
  NEIGHBOURS(
      "Lists the nodes one edge away: edge kind, direction and id, by kind then id.", "id", "edge");

  private final String description;
  private final String parameters;

  Verb(String description, String... parameters) {
    this.description = description;
    this.parameters = String.join(" ", parameters);
  }

  public String label() {
    return name().toLowerCase(Locale.ROOT);
  }

  public String description() {
    return description;
  }

  public List<String> parameters() {
    return List.of(parameters.split(" "));
  }
}
