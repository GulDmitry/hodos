package dev.hodos.core.index;

import dev.hodos.core.index.Parameter.Domain;
import java.util.List;
import java.util.Locale;

public enum Verb {
  INDEX(
      "Lists every requirement of the tree, one line each: its id and a one-sentence summary. Call"
          + " it first on a tree you do not know, or when route and search miss. A long index is"
          + " cut at its cap and ends with a continuation id. Next: open the ids that fit the"
          + " task.",
      1),
  ROUTE(
      "Ranks the capabilities a task touches: governs globs matching a path it names first, then"
          + " search over its words; each with its best requirement ids. A tree that declares no"
          + " capability gets its documents ranked instead. Call it first with the"
          + " task in your own words or a file path it changes. Next: open the ids it names, or"
          + " search for words inside a capability.",
      1),
  SEARCH(
      "Ranks the tree's nodes by BM25 over the query's words, one line per node. Call it when you"
          + " know words of what you need but not its id; narrow it with kind. Best node first."
          + " Next: open the ids that fit.",
      1),
  OPEN(
      "Prints one to five nodes' own source text as written, in the order asked: a requirement"
          + " with its scenarios. Call it once you hold ids from index, route, search or"
          + " neighbours; ask for several in one call. Next: neighbours of an id to follow its"
          + " links, code and tests.",
      5),
  NEIGHBOURS(
      "Lists the nodes one edge away: edge kind, direction and id, by kind then id. Call it to"
          + " follow what a node links, governs, tests or supersedes; narrow it with edge. Next:"
          + " open the ids it names.",
      1);

  private final String description;
  private final int most;

  Verb(String description, int most) {
    this.description = description;
    this.most = most;
  }

  public String label() {
    return name().toLowerCase(Locale.ROOT);
  }

  public String description() {
    return description;
  }

  public List<Parameter> schema() {
    return switch (this) {
      case INDEX -> List.of();
      case ROUTE ->
          List.of(
              Parameter.text(
                  "task", "The task in your own words, or a file path it changes.", true));
      case SEARCH ->
          List.of(
              Parameter.text("query", "Words of what you look for.", true),
              new Parameter("kind", "Only nodes of this kind.", false, false, Domain.NODE_KIND));
      case OPEN ->
          List.of(
              new Parameter(
                  "id",
                  "One to five node ids, as index, route, search or neighbours print them.",
                  true,
                  true,
                  Domain.TEXT));
      case NEIGHBOURS ->
          List.of(
              Parameter.text("id", "The node id whose edges to follow.", true),
              new Parameter("edge", "Only edges of this kind.", false, false, Domain.EDGE_KIND));
    };
  }

  public List<String> parameters() {
    return schema().stream().map(Parameter::name).toList();
  }

  public int most() {
    return most;
  }

  public boolean takes(int count) {
    int named = parameters().size();
    return count >= named && count < named + most;
  }
}
