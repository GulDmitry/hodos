package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.NodeKind;
import java.util.List;
import java.util.Optional;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class SynonymsTest {

  @Test
  void queryByAliasEqualsQueryByCanonicalName() {
    Index index =
        new TestIndexBuilder()
            .term("cart", "basket")
            .node("glossary#term:cart", NodeKind.TERM, "cart", "Also called basket.")
            .node("shop#requirement:pay", NodeKind.REQUIREMENT, "Pay", "The cart is paid.")
            .node("shop#requirement:fill", NodeKind.REQUIREMENT, "Fill", "A basket fills.")
            .build();
    Search search = new Search(index, Dense.off());

    String byAlias = search.answer("basket", Optional.empty());

    assertThat(byAlias)
        .isEqualTo(search.answer("cart", Optional.empty()))
        .contains("shop#requirement:pay", "shop#requirement:fill");
  }

  @Test
  void queryHoldingMultiWordAliasAddsTheNameAndEveryAliasAndWordlessAliasIsNone() {
    Synonyms synonyms =
        new Synonyms(
            new Index(
                List.of(),
                List.of(),
                List.of(
                    new IndexTerm("cart", List.of("shopping basket"), "glossary#term:cart"),
                    new IndexTerm("bag", List.of("sack", "–"), "glossary#term:bag")),
                new Postings(new TreeMap<>(), new TreeMap<>()),
                List.of(),
                IndexMeta.of("", "", "", new TreeMap<>())));

    List<String> expanded = synonyms.expanded(List.of("a", "shopping", "basket"));

    assertThat(expanded).containsExactly("a", "shopping", "basket", "cart", "shopping", "basket");
  }
}
