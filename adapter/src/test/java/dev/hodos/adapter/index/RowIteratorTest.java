package dev.hodos.adapter.index;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.junit.jupiter.api.Test;

class RowIteratorTest {

  private final List<TableLines.Row> raw =
      List.of(
          new TableLines.Row(PostingBlocks.rawKey("gate", "a"), PostingBlocks.rawValue(2, 5)),
          new TableLines.Row(PostingBlocks.rawKey("gate", "b"), PostingBlocks.rawValue(3, 4)));

  @Test
  void whenRowsAreDrainedAtOnceThenTheyComeInTheOrderOfOneByOne() {
    Iterator<TableLines.Row> oneByOne = PostingBlocks.rows(raw.iterator());
    List<TableLines.Row> expected = new ArrayList<>();
    while (oneByOne.hasNext()) {
      expected.add(oneByOne.next());
    }
    List<TableLines.Row> drained = new ArrayList<>();

    PostingBlocks.rows(raw.iterator()).forEachRemaining(drained::add);

    assertThat(drained).hasSize(2).isEqualTo(expected);
  }

  @Test
  void whenOneRowIsRemovedThenTheStreamRefusesIt() {
    Iterator<TableLines.Row> rows = PostingBlocks.rows(raw.iterator());

    assertThatThrownBy(rows::remove).isInstanceOf(UnsupportedOperationException.class);
  }
}
