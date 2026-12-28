package dev.hodos.core.index;

import java.util.Comparator;
import java.util.Optional;

public final class Lookup {

  private final IndexReads reads;

  public Lookup(IndexReads reads) {
    this.reads = reads;
  }

  public Optional<IndexNode> node(String id) {
    return reads.node(id);
  }

  public String unknown(String id) {
    return "no node has the id `"
        + id
        + "`"
        + Words.of(id).stream()
            .flatMap(word -> reads.terms(word).stream())
            .distinct()
            .sorted(Comparator.comparing(IndexTerm::name).thenComparing(IndexTerm::node))
            .filter(term -> term.aliases().contains(id))
            .findFirst()
            .map(term ->
                "; it is an alias of the term `"
                    + term.name()
                    + "` (`"
                    + term.node()
                    + "`), not an id")
            .orElse("");
  }
}
