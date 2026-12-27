package dev.hodos.nav;

import dev.hodos.core.config.Caps;
import dev.hodos.core.index.ConcernRule;
import dev.hodos.core.index.ConcernVocabulary;
import dev.hodos.core.index.Dense;
import dev.hodos.core.index.Index;
import dev.hodos.core.index.Summaries;
import dev.hodos.core.port.SpecTree;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

public record Corpus(
    String name,
    Index index,
    SpecTree tree,
    Caps caps,
    Optional<String> indexPage,
    Supplier<Dense> dense,
    Summaries generated,
    Optional<Set<String>> concerns,
    ConcernRule concernRule) {

  public Corpus(
      String name,
      Index index,
      SpecTree tree,
      Caps caps,
      Optional<String> indexPage,
      Supplier<Dense> dense) {
    this(
        name,
        index,
        tree,
        caps,
        indexPage,
        dense,
        new Summaries(List.of()),
        Optional.empty(),
        new ConcernRule(ConcernVocabulary.none()));
  }
}
