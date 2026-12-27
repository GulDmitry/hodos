package dev.hodos.nav;

import dev.hodos.core.config.Caps;
import dev.hodos.core.config.TokenCaps;
import dev.hodos.core.index.ConcernRule;
import dev.hodos.core.index.ConcernVocabulary;
import dev.hodos.core.index.Dense;
import dev.hodos.core.index.GeneratedSummary;
import dev.hodos.core.index.IndexCompiler;
import dev.hodos.core.index.IndexMeta;
import dev.hodos.core.index.Summaries;
import dev.hodos.core.index.Summary;
import dev.hodos.core.port.SpecTree;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

final class TestCorpusSettingsBuilder {

  private Dense dense = Dense.off();
  private Optional<Set<String>> concerns = Optional.empty();
  private List<GeneratedSummary> generated = List.of();

  TestCorpusSettingsBuilder dense(Dense ranked) {
    dense = ranked;
    return this;
  }

  TestCorpusSettingsBuilder concerns(Set<String> ids) {
    concerns = Optional.of(ids);
    return this;
  }

  TestCorpusSettingsBuilder generated(List<GeneratedSummary> kept) {
    generated = kept;
    return this;
  }

  Corpus corpus(SpecTree tree, Optional<String> indexPage, int flatIndexTokens) {
    return new Corpus(
        "abc",
        new IndexCompiler(new Summary(200))
            .compile(tree, IndexMeta.of("abc-25", "dialect@1", "", new TreeMap<>())),
        tree,
        new Caps(200, flatIndexTokens, new TokenCaps(2000, 2000, 2000, 2000, 2000), 5, 3, 10),
        indexPage,
        () -> dense,
        new Summaries(generated),
        new Corpus.Concern(concerns, new ConcernRule(ConcernVocabulary.none())));
  }
}
