package dev.hodos.buildtools;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.InstantSource;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HotSpotsTest {

  private static final InstantSource NOW =
      InstantSource.fixed(Instant.parse("2026-12-27T00:00:00Z"));
  private static final String LOG =
      """
      \u001ea1\u001f2026-12-20T10:00:00Z\u001fClass\u001cboundary\u001f\n
      core/src/main/java/dev/hodos/Alpha.java
      core/src/test/java/dev/hodos/AlphaTest.java
      \u001eb2\u001f2026-12-22T10:00:00Z\u001fClass\u001cboundary\u001f\n
      core/src/main/java/dev/hodos/Alpha.java
      core/src/main/java/dev/hodos/Beta.java
      \u001ec3\u001f2026-12-23T10:00:00Z\u001fCase\u001cnew x\u001f\n
      core/src/main/java/dev/hodos/Beta.java
      \u001ed4\u001f2026-10-01T10:00:00Z\u001fClass\u001cboundary\u001f\n
      core/src/main/java/dev/hodos/Beta.java
      """;

  @TempDir private Path directory;

  @Test
  void whenClassHasTheMostFixCommitsInThirtyDaysThenItIsFirstWithItsCountAndLines()
      throws IOException {
    Files.createDirectories(directory.resolve("core/src/main/java/dev/hodos"));
    Files.writeString(directory.resolve("core/src/main/java/dev/hodos/Alpha.java"), "a\nb\nc\n");

    assertThat(new HotSpots(LOG, directory, NOW).ranking())
        .startsWith(
            "Alpha: 2 fix commits in 30 days, 3 lines", "Beta: 1 fix commits in 30 days, 0 lines");
  }

  @Test
  void whenTheTopCountIsAboveTheMaximumThenTheTaskFailsNamingTheClass() {
    assertThat(new HotSpots(LOG, directory, NOW).judge(1, false))
        .singleElement()
        .asString()
        .contains("Alpha has 2 fix commits")
        .contains("above `hotSpots.max` 1");
  }

  @Test
  void whenTheTopCountIsBelowTheMaximumThenItAsksToLowerIt() {
    assertThat(new HotSpots(LOG, directory, NOW).judge(3, false))
        .singleElement()
        .asString()
        .contains("below `hotSpots.max` 3")
        .contains("lower it");
    assertThat(new HotSpots(LOG, directory, NOW).judge(2, false)).isEqualTo(List.of());
  }

  @Test
  void whenTheCheckoutIsShallowThenItFailsNamingTheMissingHistory() {
    assertThat(new HotSpots(LOG, directory, NOW).judge(2, true))
        .singleElement()
        .asString()
        .contains("the checkout is shallow")
        .contains("history of the last 30 days is missing");
  }
}
