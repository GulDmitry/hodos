package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.NodeKind;
import org.junit.jupiter.api.Test;

class LookupTest {

  @Test
  void aliasGivenAsIdIsNamedWithTheTermItAliases() {
    Index index = new TestIndexBuilder().term("cart", "basket").build();

    assertThat(new Lookup(index).unknown("basket"))
        .isEqualTo(
            "no node has the id `basket`; it is an alias of the term `cart`"
                + " (`glossary#term:cart`), not an id");
  }

  @Test
  void idNoNodeOrAliasCarriesIsNamedAlone() {
    Index index = new TestIndexBuilder().term("cart", "basket").build();

    assertThat(new Lookup(index).unknown("trolley")).isEqualTo("no node has the id `trolley`");
  }

  @Test
  void nodeIsFoundByItsCanonicalIdOnly() {
    Index index =
        new TestIndexBuilder()
            .node("check#requirement:a", NodeKind.REQUIREMENT, "A", "")
            .node("check#requirement:b", NodeKind.REQUIREMENT, "B", "")
            .build();

    assertThat(new Lookup(index).node("check#requirement:b")).map(IndexNode::title).contains("B");
  }
}
