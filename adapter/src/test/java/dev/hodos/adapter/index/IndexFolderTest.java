package dev.hodos.adapter.index;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.adapter.fuzz.TestFuzzFolderBuilder;
import dev.hodos.core.index.Index;
import dev.hodos.core.index.Segment;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class IndexFolderTest {

  @TempDir private Path root;

  @Property(seed = "21")
  boolean whenAnyIndexIsWrittenAndReadByLookupThenEveryReadEqualsTheInMemoryIndex(
      @ForAll long seed, @ForAll @IntRange(min = 1, max = 300) int nodes) throws IOException {
    TestIndexBuilder builder = new TestIndexBuilder(seed, nodes);
    Index index = builder.index();
    try (TestFuzzFolderBuilder folder = new TestFuzzFolderBuilder()) {
      IndexFolder written = new IndexFolder(folder.root().resolve(".hodos"));
      written.write(index);
      return builder.reads(written.open().orElseThrow(), index).equals(builder.reads(index, index))
          && written.read().equals(Optional.of(index));
    }
  }

  @Property(seed = "22")
  boolean whenSegmentsArriveInAnyOrderThenTheFolderIsEqualByteForByte(
      @ForAll long seed, @ForAll @IntRange(min = 1, max = 200) int nodes) throws IOException {
    TestIndexBuilder builder = new TestIndexBuilder(seed, nodes);
    Index index = builder.index();
    List<Segment> shuffled = new ArrayList<>(builder.segments(index, 7));
    Collections.shuffle(shuffled, new Random(seed));
    try (TestFuzzFolderBuilder one = new TestFuzzFolderBuilder();
        TestFuzzFolderBuilder two = new TestFuzzFolderBuilder()) {
      new IndexFolder(one.root().resolve(".hodos"))
          .write(builder.segments(index, 7).iterator(), index.routes().iterator(), index.meta());
      new IndexFolder(two.root().resolve(".hodos"))
          .write(shuffled.iterator(), index.routes().reversed().iterator(), index.meta());
      return new IndexFolder(one.root().resolve(".hodos"))
              .read()
              .equals(new IndexFolder(two.root().resolve(".hodos")).read())
          && one.sameBytesAs(two, ".hodos/index");
    }
  }

  @Test
  void whenOneThreadHasLockedTheFolderThenAnotherThreadLocksItAfterwards() throws Exception {
    IndexFolder folder = new IndexFolder(root.resolve(".hodos"));

    String first = CompletableFuture.supplyAsync(() -> folder.locked(() -> "one")).get(10, SECONDS);
    String second =
        CompletableFuture.supplyAsync(() -> folder.locked(() -> "two")).get(10, SECONDS);

    assertThat(first + second).isEqualTo("onetwo");
  }

  @Test
  void whenTheFolderHoldsTheMarkerOrCutTableThenItReadsAsNoIndex() throws IOException {
    Index index = new TestIndexBuilder(5, 20).index();
    IndexFolder folder = new IndexFolder(root.resolve(".hodos"));
    folder.write(index);
    Path marker = root.resolve(".hodos/index/building");
    Files.createFile(marker);

    Optional<Index> marked = folder.read();
    Files.delete(marker);
    Path table = root.resolve(".hodos/index/nodes.tbl");
    Files.write(
        table, java.util.Arrays.copyOf(Files.readAllBytes(table), (int) Files.size(table) - 5));

    assertThat(marked).isEmpty();
    assertThat(folder.read()).isEmpty();
    assertThat(folder.open()).isEmpty();
  }

  @Test
  void whenAnOlderBuildsIndexJsonIsThereThenWritingRemovesIt() throws IOException {
    Path old = root.resolve(".hodos/index.json");
    Files.createDirectories(old.getParent());
    Files.writeString(old, "{}");

    new IndexFolder(root.resolve(".hodos")).write(new TestIndexBuilder(3, 5).index());

    assertThat(old).doesNotExist();
    assertThat(root.resolve(".hodos/index/building")).doesNotExist();
  }

  @Test
  void whenNothingWasWrittenThenTheFolderReadsAsNoIndex() {
    assertThat(new IndexFolder(root.resolve(".hodos")).read()).isEmpty();
  }
}
