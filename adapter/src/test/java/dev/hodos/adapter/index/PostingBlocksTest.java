package dev.hodos.adapter.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.index.Posting;
import dev.hodos.core.index.PostingList;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PostingBlocksTest {

  @TempDir private Path folder;

  @Test
  void whenWordStandsInMoreThanOneBlockOfNodesThenEachBlockNamesItsHighestWeightAndShortestLength()
      throws IOException {
    List<TableLines.Row> raw = new ArrayList<>();
    IntStream.range(0, 300)
        .forEach(i ->
            raw.add(
                new TableLines.Row(
                    PostingBlocks.rawKey("gate", String.format("n%03d", i)),
                    PostingBlocks.rawValue(i % 7 + 1, 100 - i % 50))));
    raw.add(
        new TableLines.Row(PostingBlocks.rawKey("gates", "n001"), PostingBlocks.rawValue(2, 9)));
    SortedTableWriter.write(folder, "postings", PostingBlocks.rows(raw.iterator()));

    PostingList list = PostingBlocks.of(new SortedTableReader(folder, "postings"), "gate");

    assertThat(list.count()).isEqualTo(300);
    assertThat(list.blockCount()).isEqualTo(3);
    assertThat(list.blockMaxWeight(0)).isEqualTo(7);
    assertThat(list.blockMinLength(2)).isEqualTo(51);
    assertThat(list.block(2)).hasSize(44).first().isEqualTo(new Posting("n256", 5, 94));
  }

  @Test
  void whenWordHasNoPostingsThenTheListIsEmpty() throws IOException {
    SortedTableWriter.write(
        folder, "postings", PostingBlocks.rows(List.<TableLines.Row>of().iterator()));

    PostingList list = PostingBlocks.of(new SortedTableReader(folder, "postings"), "gate");

    assertThat(list.count()).isZero();
    assertThat(list.blockCount()).isZero();
  }
}
