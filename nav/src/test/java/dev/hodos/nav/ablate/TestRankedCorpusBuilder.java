package dev.hodos.nav.ablate;

import dev.hodos.core.config.Caps;
import dev.hodos.core.config.TokenCaps;
import dev.hodos.core.index.ConcernRule;
import dev.hodos.core.index.ConcernVocabulary;
import dev.hodos.core.index.Dense;
import dev.hodos.core.index.IndexCompiler;
import dev.hodos.core.index.IndexMeta;
import dev.hodos.core.index.Summaries;
import dev.hodos.core.index.Summary;
import dev.hodos.core.port.SpecTree;
import dev.hodos.nav.Corpus;
import java.util.List;
import java.util.Optional;
import java.util.TreeMap;

final class TestRankedCorpusBuilder {

  private String name = "a";

  TestRankedCorpusBuilder named(String value) {
    name = value;
    return this;
  }

  Corpus corpus(SpecTree tree) {
    return new Corpus(
        name,
        new IndexCompiler(new Summary(200))
            .compile(tree, IndexMeta.of("abc-25", "openspec@1", "", new TreeMap<>())),
        tree,
        new Caps(200, 2000, new TokenCaps(2000, 2000, 2000, 2000, 2000), 5, 3, 10),
        Optional.empty(),
        Dense::off,
        new Summaries(List.of()),
        new Corpus.Concern(Optional.empty(), new ConcernRule(ConcernVocabulary.none())));
  }
}
