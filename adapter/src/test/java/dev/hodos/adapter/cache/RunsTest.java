package dev.hodos.adapter.cache;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RunsTest {

  @TempDir private Path folder;

  @Test
  void aRunsFileNamingTheLastAndTheBeforeRunKeepsEachNameInItsOwnSet() throws IOException {
    Path file = folder.resolve("runs");
    String a = "a".repeat(64);
    String b = "b".repeat(64);
    Files.writeString(file, "last\n" + a + "\nbefore\n" + b + "\n");

    Runs runs = Runs.read(file).orElseThrow();

    assertThat(runs.last()).containsExactly(a);
    assertThat(runs.before()).containsExactly(b);
  }

  @Test
  void aRunsFileNamingAnEntryThatIsNoCacheEntryIsNotRead() throws IOException {
    Path file = folder.resolve("runs");
    Files.writeString(file, "last\nnot-an-entry\nbefore\n" + "b".repeat(64) + "\n");

    assertThat(Runs.read(file)).isEmpty();
  }
}
