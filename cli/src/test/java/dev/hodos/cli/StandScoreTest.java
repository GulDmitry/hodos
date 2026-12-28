package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StandScoreTest {

  private final Path stands =
      Path.of(System.getProperty("hodos.root")).resolve("cli/src/test/resources/.stand");

  @TempDir private Path folder;

  @Test
  void gateFolderHoldingOnlyItsCleanTreeFailsNamingTheGate() throws IOException {
    Files.createDirectories(folder.resolve("markers/clean"));
    Files.writeString(folder.resolve("markers/clean/expected.txt"), "");

    assertThatThrownBy(() -> StandScore.gates(folder, Set.of()))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("gate `markers`");
  }

  @Test
  void gateFolderWithNoCleanTreeFailsNamingTheGate() throws IOException {
    Files.createDirectories(folder.resolve("leaks/term"));
    Files.writeString(folder.resolve("leaks/term/expected.txt"), "a.md:1: x [leaks]\n");
    Files.createDirectories(folder.resolve("leaks/other"));
    Files.writeString(folder.resolve("leaks/other/expected.txt"), "a.md:1: y [leaks]\n");

    assertThatThrownBy(() -> StandScore.gates(folder, Set.of()))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("gate `leaks`");
  }

  @Test
  void scoreRunTwiceOverOneTreeGivesEqualBytes() throws IOException {
    String first = StandScore.gates(stands, Set.of("markers", "outcomes"));
    String second = StandScore.gates(stands, Set.of("markers", "outcomes"));

    assertThat(second).isEqualTo(first).contains("markers\tmarker\t1\t1\t0");
  }

  @Test
  void plantedTreeIsFoundOnceAndTheCleanTreeHoldsNothing() throws IOException {
    List<String> rows = StandScore.gates(stands, Set.of("markers")).lines().toList();

    assertThat(rows)
        .containsExactly(
            "gate\tclass\tplanted\tfound\textra",
            "markers\tclean\t0\t0\t0",
            "markers\tmarker\t1\t1\t0");
  }

  @Test
  void treePlantedWithAnUnreadableInputScoresZeroFoundAndZeroExtra() throws IOException {
    assertThat(StandScore.gates(stands, Set.of("copy"))).contains("copy\tunparsable\t0\t0\t0");
  }

  @Test
  void scoreRunLeavesNoCopyOfAPlantedTreeInTheTemporaryFolder() throws IOException {
    Path temporary = Path.of(System.getProperty("java.io.tmpdir"));
    try (Stream<Path> before = Files.list(temporary)) {
      Set<Path> earlier =
          before
              .filter(each -> each.getFileName().toString().startsWith("stand-score"))
              .collect(Collectors.toSet());

      StandScore.gates(stands, Set.of("markers"));

      try (Stream<Path> after = Files.list(temporary)) {
        assertThat(after.filter(each -> each.getFileName().toString().startsWith("stand-score")))
            .allMatch(earlier::contains);
      }
    }
  }
}
