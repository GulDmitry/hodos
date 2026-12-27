package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class StoreReadsTest {

  @Test
  void whenAStorePageOfThreeRequirementsIsReadThenTheIndexGivesAtMostSixRows() {
    TestIndexBuilder tree = new TestIndexBuilder();
    IntStream.range(0, 30)
        .forEach(each ->
            tree.requirement(
                "business/ordering/cart/spec.md",
                "Carts hold item " + each,
                each + 1,
                "check: A cart SHALL hold item " + each + "."));
    FakeCountingIndexReads counted = new FakeCountingIndexReads(tree.build());

    new StoreReads(counted, "business/ordering").requirements("", 3);

    assertThat(counted.requirementRowsRead()).isLessThanOrEqualTo(6);
  }

  @ParameterizedTest
  @ValueSource(ints = {100, 1000})
  void
      whenTheSecondStoresIdsAllSortAfterTheFirstsThenItsFirstPageReadsNoMoreRowsInATenTimesLargerTree(
          int firstStoreSize) {
    TestIndexBuilder tree = new TestIndexBuilder();
    IntStream.range(0, firstStoreSize)
        .forEach(each ->
            tree.requirement(
                "business/archive/cart/spec.md",
                "Alpha item " + each,
                each + 1,
                "check: An alpha SHALL hold item " + each + "."));
    IntStream.range(0, 30)
        .forEach(each ->
            tree.requirement(
                "business/ordering/cart/spec.md",
                "Zulu item " + each,
                each + 1,
                "check: A zulu SHALL hold item " + each + "."));
    FakeCountingIndexReads counted = new FakeCountingIndexReads(tree.build());

    new StoreReads(counted, "business/ordering").requirements("", 3);

    assertThat(counted.requirementRowsRead()).isLessThanOrEqualTo(6);
  }
}
