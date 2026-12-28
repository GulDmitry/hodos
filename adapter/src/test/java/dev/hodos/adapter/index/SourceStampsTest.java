package dev.hodos.adapter.index;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.adapter.filesystem.TestSpecPagesBuilder;
import dev.hodos.core.digest.Sha256;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.SortedMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SourceStampsTest {

  @TempDir private Path root;

  @Test
  void whenNoSourceChangedThenFreshnessOpensNoSourceFile() {
    new TestSpecPagesBuilder(root)
        .page("a.md", "# a\n")
        .modified("a.md", Instant.now().minusSeconds(3600));
    SourceStamps stamps = new SourceStamps(root, root.resolve(".hodos"), true);
    stamps.hashes(List.of("a.md"), _ -> "# a\n");

    SortedMap<String, String> hashes =
        stamps.hashes(
            List.of("a.md"),
            path -> {
              throw new UncheckedIOException(new IOException("opened " + path));
            });

    assertThat(hashes).containsEntry("a.md", Sha256.of("# a\n"));
  }

  @Test
  void whenOneSourceChangesInPlaceWithItsSizeAndTimeKeptThenItIsHashedAndTheIndexIsRebuilt() {
    Instant inside = Instant.now().plusSeconds(3600);
    TestSpecPagesBuilder pages =
        new TestSpecPagesBuilder(root).page("a.md", "# a\n").modified("a.md", inside);
    SourceStamps stamps = new SourceStamps(root, root.resolve(".hodos"), true);
    stamps.hashes(List.of("a.md"), _ -> "# a\n");
    pages.page("a.md", "# b\n").modified("a.md", inside);

    SortedMap<String, String> hashes = stamps.hashes(List.of("a.md"), _ -> "# b\n");

    assertThat(hashes).containsEntry("a.md", Sha256.of("# b\n"));
  }

  @Test
  void whenTheCacheIsOffThenEverySourceIsHashed() {
    new TestSpecPagesBuilder(root)
        .page("a.md", "# a\n")
        .modified("a.md", Instant.now().minusSeconds(3600));
    new SourceStamps(root, root.resolve(".hodos"), true).hashes(List.of("a.md"), _ -> "# a\n");
    SourceStamps off = new SourceStamps(root, root.resolve(".hodos"), false);

    assertThatThrownBy(() ->
            off.hashes(
                List.of("a.md"),
                path -> {
                  throw new UncheckedIOException(new IOException("opened " + path));
                }))
        .isInstanceOf(UncheckedIOException.class)
        .hasMessageContaining("opened a.md");
  }

  @ParameterizedTest
  @CsvSource({"# b b, 7200", "# b, 3600"})
  void whenOneSourceChangesItsSizeOrItsTimeThenItIsHashed(String now, long age) {
    new TestSpecPagesBuilder(root)
        .page("a.md", "# a")
        .modified("a.md", Instant.now().minusSeconds(7200));
    SourceStamps stamps = new SourceStamps(root, root.resolve(".hodos"), true);
    stamps.hashes(List.of("a.md"), _ -> "# a");
    new TestSpecPagesBuilder(root)
        .page("a.md", now)
        .modified("a.md", Instant.now().minusSeconds(age));

    SortedMap<String, String> hashes = stamps.hashes(List.of("a.md"), _ -> now);

    assertThat(hashes).containsEntry("a.md", Sha256.of(now));
  }
}
