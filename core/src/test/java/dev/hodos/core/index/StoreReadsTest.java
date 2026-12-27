package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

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
}
