package dev.hodos.nav.ablate;

import dev.hodos.core.index.IndexCompiler;
import dev.hodos.core.index.Summaries;
import dev.hodos.core.index.Summary;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.port.Mutator;
import dev.hodos.core.port.SpecTree;
import dev.hodos.nav.Corpus;

public record Injection(Injector injector, Mutator mutator, long seed) {

  public Corpus into(Corpus clean, Summaries summaries, double rate) {
    MutatedTree tree = injector.inject(clean.tree(), new Sample(rate, seed), mutator);
    if (tree.injected() == 0) {
      throw new CaseException(
          "no `" + injector.defect() + "` to inject into the corpus `" + clean.name() + "`");
    }
    return of(clean, summaries, tree);
  }

  /** The corpus whose tree is {@code tree}, indexed as the clean one was. */
  public static Corpus of(Corpus clean, Summaries summaries, SpecTree tree) {
    return new Corpus(
        clean.name(),
        summaries.served(
            new IndexCompiler(new Summary(clean.caps().summaryChars()))
                .compile(tree, clean.index().meta()),
            tree),
        tree,
        clean.caps(),
        clean.indexPage(),
        clean.dense(),
        clean.generated(),
        clean.concern());
  }
}
