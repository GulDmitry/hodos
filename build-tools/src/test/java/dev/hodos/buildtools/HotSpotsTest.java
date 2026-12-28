package dev.hodos.buildtools;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HotSpotsTest {

  @TempDir private Path directory;

  @Test
  void whenClassHasTheMostFixCommitsInTheWindowThenItIsFirstWithItsCountAndLines()
      throws IOException {
    Files.createDirectories(directory.resolve("core/src/main/java/dev/hodos"));
    Files.writeString(directory.resolve("core/src/main/java/dev/hodos/Alpha.java"), "a\nb\nc\n");

    assertThat(new HotSpots(TestHotSpotsLogBuilder.LOG, directory).ranking())
        .startsWith(
            "Alpha: 2 fix commits in the window, 3 lines",
            "Beta: 1 fix commits in the window, 0 lines");
  }

  @Test
  void whenTheTopCountIsAboveTheMaximumThenTheTaskFailsNamingTheClass() {
    assertThat(new HotSpots(TestHotSpotsLogBuilder.LOG, directory).judge(1, false))
        .singleElement()
        .asString()
        .contains("Alpha has 2 fix commits")
        .contains("above `hotSpots.max` 1");
  }

  @Test
  void whenTheTopCountIsBelowTheMaximumThenItAsksToLowerIt() {
    assertThat(new HotSpots(TestHotSpotsLogBuilder.LOG, directory).judge(3, false))
        .singleElement()
        .asString()
        .contains("below `hotSpots.max` 3")
        .contains("lower it");
    assertThat(new HotSpots(TestHotSpotsLogBuilder.LOG, directory).judge(2, false))
        .isEqualTo(List.of());
  }

  @Test
  void whenTheCheckoutIsShallowThenItFailsNamingTheMissingHistory() {
    assertThat(new HotSpots(TestHotSpotsLogBuilder.LOG, directory).judge(2, true))
        .singleElement()
        .asString()
        .contains("the checkout is shallow")
        .contains("history of the window is missing");
  }
}
