package dev.hodos.core.index;

import java.util.List;
import java.util.Locale;

public enum Verb {
  INDEX("Prints the flat index: one line per requirement, its id and its summary.", 1),
  ROUTE(
      "Ranks the capabilities a task touches: governs globs matching a path it names first, then"
          + " search over its words; each with its best requirement ids.",
      1,
      "task"),
  SEARCH(
      "Ranks the tree's nodes by BM25 over the query's words, one line per node.",
      1,
      "query",
      "kind"),
  OPEN(
      "Prints one to five nodes' own source text as written, in the order asked: a requirement"
          + " with its scenarios.",
      5,
      "id"),
  NEIGHBOURS(
      "Lists the nodes one edge away: edge kind, direction and id, by kind then id.",
      1,
      "id",
      "edge");

  private final String description;
  private final int most;
  private final String parameters;

  Verb(String description, int most, String... parameters) {
    this.description = description;
    this.most = most;
    this.parameters = String.join(" ", parameters);
  }

  public String label() {
    return name().toLowerCase(Locale.ROOT);
  }

  public String description() {
    return description;
  }

  public List<String> parameters() {
    return parameters.isEmpty() ? List.of() : List.of(parameters.split(" "));
  }

  public int most() {
    return most;
  }

  public boolean takes(int count) {
    int named = parameters().size();
    return count >= named && count < named + most;
  }
}
