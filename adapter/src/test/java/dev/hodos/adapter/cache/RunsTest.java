package dev.hodos.adapter.cache;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RunsTest {

  private static final String A = "a".repeat(64);
  private static final String B = "b".repeat(64);

  @TempDir private Path folder;

  @Test
  void aRunsFileNamingTheLastAndTheBeforeRunKeepsEachNameInItsOwnSet() throws IOException {
    Path file = folder.resolve("runs");
    Files.writeString(file, "last\n" + A + "\nbefore\n" + B + "\n");

    Runs runs = Runs.read(file).orElseThrow();

    assertThat(runs.last()).containsExactly(A);
    assertThat(runs.before()).containsExactly(B);
  }

  @Test
  void aRunsFileNamingAnEntryThatIsNoCacheEntryIsNotRead() throws IOException {
    Path file = folder.resolve("runs");
    Files.writeString(file, "last\nnot-an-entry\nbefore\n" + B + "\n");

    assertThat(Runs.read(file)).isEmpty();
  }
}
