package dev.hodos.nav;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.TaskRun;
import java.util.List;
import org.junit.jupiter.api.Test;

class AppIndexScoreTest {

  @Test
  void twoArmsOverThreeSeedsGiveOnePairedDifferenceWithItsError() {
    AppIndexScore score =
        new AppIndexScore(
            List.of(
                new TaskRun("abc-1", "stock", 1, true, 100, 4),
                new TaskRun("abc-1", "stock", 2, false, 100, 4),
                new TaskRun("abc-1", "stock", 3, false, 100, 4),
                new TaskRun("abc-2", "stock", 1, false, 100, 4),
                new TaskRun("abc-2", "stock", 2, false, 100, 4),
                new TaskRun("abc-2", "stock", 3, false, 100, 4),
                new TaskRun("abc-1", "app-index", 1, true, 300, 2),
                new TaskRun("abc-1", "app-index", 2, true, 300, 2),
                new TaskRun("abc-1", "app-index", 3, true, 300, 2),
                new TaskRun("abc-2", "app-index", 1, true, 300, 2),
                new TaskRun("abc-2", "app-index", 2, false, 300, 2),
                new TaskRun("abc-2", "app-index", 3, false, 300, 2)),
            1000);

    assertThat(score.text())
        .isEqualTo(
            """
            stock: passed 0.17 of 6 runs, 0 past the ceiling of 1000 tokens; 100.0 tokens and 4.0 \
            steps a run
            app-index: passed 0.67 of 6 runs, 0 past the ceiling of 1000 tokens; 300.0 tokens and \
            2.0 steps a run
            app-index - stock: passed 0.50, clustered error 0.17, 95% from -1.62 to 2.62 over 2 \
            clusters, few clusters
            abc-1: stock 1/3, app-index 3/3
            abc-2: stock 0/3, app-index 1/3
            """);
  }

  @Test
  void runPastTheTokenCeilingCountsAsFailed() {
    AppIndexScore score =
        new AppIndexScore(
            List.of(
                new TaskRun("abc-1", "stock", 1, true, 1001, 4),
                new TaskRun("abc-1", "stock", 2, true, 1000, 4),
                new TaskRun("abc-1", "stock", 3, true, 999, 4)),
            1000);

    assertThat(score.totals())
        .startsWith("stock: passed 0.67 of 3 runs, 1 past the ceiling of 1000 tokens");
  }

  @Test
  void twoSeedsAreRefusedNamingTheMinimum() {
    List<TaskRun> runs =
        List.of(
            new TaskRun("abc-1", "stock", 1, true, 100, 4),
            new TaskRun("abc-1", "stock", 2, true, 100, 4));

    assertThatThrownBy(() -> new AppIndexScore(runs, 1000))
        .isInstanceOf(CaseException.class)
        .hasMessage(
            "a score needs at least 3 seeds of every task in every arm; the fewest the results"
                + " hold is 2");
  }

  @Test
  void oneTaskArmAndSeedTwiceIsRefused() {
    List<TaskRun> runs =
        List.of(
            new TaskRun("abc-1", "stock", 1, true, 100, 4),
            new TaskRun("abc-1", "stock", 1, false, 100, 4),
            new TaskRun("abc-1", "stock", 2, true, 100, 4),
            new TaskRun("abc-1", "stock", 3, true, 100, 4));

    assertThatThrownBy(() -> new AppIndexScore(runs, 1000))
        .isInstanceOf(CaseException.class)
        .hasMessage("the results hold one task, arm and seed twice");
  }

  @Test
  void privateScorePrintsNoCaseId() {
    AppIndexScore score =
        new AppIndexScore(
            List.of(
                new TaskRun("abc-1", "stock", 1, true, 100, 4),
                new TaskRun("abc-1", "stock", 2, true, 100, 4),
                new TaskRun("abc-1", "stock", 3, true, 100, 4),
                new TaskRun("abc-1", "app-index", 1, true, 100, 4),
                new TaskRun("abc-1", "app-index", 2, true, 100, 4),
                new TaskRun("abc-1", "app-index", 3, false, 100, 4)),
            1000);

    assertThat(score.totals()).doesNotContain("abc-1");
  }
}
