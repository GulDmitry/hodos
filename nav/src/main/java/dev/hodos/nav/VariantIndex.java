package dev.hodos.nav;

import dev.hodos.core.index.CapabilityLines;
import dev.hodos.core.index.FlatIndex;
import dev.hodos.core.index.Index;
import dev.hodos.core.index.IndexNode;
import dev.hodos.core.index.IndexShape;
import dev.hodos.core.index.Open;
import dev.hodos.core.index.Shortlist;
import dev.hodos.core.nav.ArmSpec;
import dev.hodos.core.nav.Variant;
import java.util.function.Predicate;

final class VariantIndex {

  private static final int HALF_CAP = 4000;
  private static final int SHORTLIST_LINES = 20;

  private VariantIndex() {}

  static String shaped(ArmSpec spec, Corpus corpus, String task) {
    FlatIndex whole = new FlatIndex(corpus.caps().flatIndexTokens());
    Index index = corpus.index();
    return spec.variant()
        .map(variant -> ofVariant(variant, corpus, whole, task))
        .orElseGet(() -> whole.render(index));
  }

  private static String ofVariant(Variant variant, Corpus corpus, FlatIndex whole, String task) {
    Index index = corpus.index();
    return switch (variant) {
      case IDS, GROUPED, TERMS, CAPABILITY_PREFIX ->
          new FlatIndex(whole.cap(), shape(variant)).render(index);
      case INDEX_4000 -> new FlatIndex(HALF_CAP).render(index);
      case SHORTLIST, SHORTLIST_EXPANDED, TWO_LEVEL -> ranked(variant, corpus, whole, task);
      default -> filtered(variant, corpus, whole);
    };
  }

  private static IndexShape shape(Variant variant) {
    return switch (variant) {
      case IDS -> IndexShape.IDS;
      case GROUPED -> IndexShape.GROUPED;
      case TERMS -> IndexShape.TERMS;
      default -> IndexShape.CAPABILITY_PREFIX;
    };
  }

  private static String ranked(Variant variant, Corpus corpus, FlatIndex whole, String task) {
    Index index = corpus.index();
    return switch (variant) {
      case SHORTLIST -> new Shortlist(index, whole).top(task, SHORTLIST_LINES);
      case SHORTLIST_EXPANDED ->
          new Shortlist(corpus.generated().expanded(index, corpus.tree()), whole)
              .top(task, SHORTLIST_LINES);
      default -> new CapabilityLines(index, whole).all();
    };
  }

  private static String filtered(Variant variant, Corpus corpus, FlatIndex whole) {
    Index index = corpus.index();
    return switch (variant) {
      case GENERATED -> whole.render(corpus.generated().served(index, corpus.tree()));
      case CONCERN ->
          whole.render(
              index.where(node -> corpus.concern().ids().orElseThrow().contains(node.id())));
      case CONCERN_RULE -> whole.render(index.where(business(corpus)));
      default -> whole.render(index);
    };
  }

  private static Predicate<IndexNode> business(Corpus corpus) {
    Open open = new Open(corpus.tree());
    return node -> corpus.concern().rule().business(open.answer(node));
  }
}
