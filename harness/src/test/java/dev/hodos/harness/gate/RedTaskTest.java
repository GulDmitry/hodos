package dev.hodos.harness.gate;

import static dev.hodos.harness.gate.TestRedEndGateBuilder.HEAD_ONLY;
import static dev.hodos.harness.gate.TestRedEndGateBuilder.RANGE;
import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeBoard;
import dev.hodos.harness.port.Outcome;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RedTaskTest {

  @TempDir private Path repository;

  @Test
  void whenTheHeadIsFixupWhoseTargetOneTaskNamesThenThatTaskGetsTheNoteAndTheFirstListedGetsNone() {
    FakeBoard board =
        new FakeBoard(
            Map.of("In Progress", "ABC-3 - other ABC-7 - owner"),
            Map.of("ABC-3", "nothing", "ABC-7", "Done: Stream 1 (The loop runs) aaa1111"));
    Map<String, Outcome> git =
        Map.of(
            RANGE,
            new Outcome(
                0,
                "bbb2222\tfixup! The loop runs\nccc3333\tunrelated\naaa1111\tThe loop runs\n",
                "",
                false));

    List<String> notes = new TestRedEndGateBuilder(repository).redEndGate(board, git);

    assertThat(notes).hasSize(1);
    assertThat(notes.get(0)).startsWith("ABC-7: Red end gate");
  }

  @Test
  void whenTheHeadIsNoFixupAndOneTaskNamesItsShortHashThenThatTaskGetsTheNote() {
    FakeBoard board =
        new FakeBoard(
            Map.of("In Progress", "ABC-3 - other ABC-7 - owner"),
            Map.of("ABC-7", "a commit abc1234 landed"));
    Map<String, Outcome> git =
        Map.of(RANGE, new Outcome(0, "abc1234\tA plain commit\n", "", false));

    List<String> notes = new TestRedEndGateBuilder(repository).redEndGate(board, git);

    assertThat(notes).hasSize(1);
    assertThat(notes.get(0)).startsWith("ABC-7: Red end gate");
  }

  @Test
  void whenNoNoteNamesTheGroupCommitsThenTheNewestInProgressTaskElseTheFirstOpenOneGetsTheNote() {
    Map<String, Outcome> git =
        Map.of(RANGE, new Outcome(0, "abc1234\tfixup! A target\n", "", false));

    TestRedEndGateBuilder gate = new TestRedEndGateBuilder(repository);
    List<String> inProgress =
        gate.redEndGate(
            new FakeBoard(Map.of("In Progress", "ABC-3 - a ABC-7 - b", "To Do", "ABC-9 - c")), git);
    List<String> toDo =
        gate.redEndGate(
            new FakeBoard(Map.of("In Progress", "", "To Do", "ABC-9 - c ABC-11 - d")), git);

    assertThat(inProgress).singleElement().asString().startsWith("ABC-3: Red end gate");
    assertThat(toDo).singleElement().asString().startsWith("ABC-9: Red end gate");
  }

  @Test
  void whenTheUpstreamIsUnknownThenTheHeadAloneIsTheGroup() {
    FakeBoard board =
        new FakeBoard(
            Map.of("In Progress", "ABC-3 - a ABC-7 - b"), Map.of("ABC-7", "landed abc1234"));
    Map<String, Outcome> git =
        Map.of(
            RANGE,
            new Outcome(128, "", "no upstream", false),
            HEAD_ONLY,
            new Outcome(0, "abc1234\tA plain commit\n", "", false));

    assertThat(new TestRedEndGateBuilder(repository).redEndGate(board, git))
        .singleElement()
        .asString()
        .startsWith("ABC-7: Red");
  }

  @Test
  void whenTheMergedBranchNamesOneTaskAndItsSuiteIsRedThenThatTaskGetsTheNoteNotTheFirstListed() {
    FakeBoard board = new FakeBoard(Map.of("In Progress", "ABC-3 - a ABC-7 - b"));

    assertThat(new TestRedMergeBuilder(repository).redMerge(board, Map.of(), "abc-7-s1"))
        .singleElement()
        .asString()
        .startsWith("ABC-7: Red merge checks");
  }

  @Test
  void
      whenTheBranchNamesNoTaskAndItsPicksAreFixupsOfTheCommitOneTaskNamesThenThatTaskGetsTheNote() {
    FakeBoard board =
        new FakeBoard(
            Map.of("In Progress", "ABC-3 - a ABC-7 - b"), Map.of("ABC-7", "fixup of aaa1111"));
    Map<String, Outcome> git =
        Map.of(
            "log --format=%h%x09%s @{upstream}..HEAD",
            new Outcome(0, "bbb2222\tfixup! The target\naaa1111\tThe target\n", "", false));

    assertThat(new TestRedMergeBuilder(repository).redMerge(board, git, "agent-one"))
        .singleElement()
        .asString()
        .startsWith("ABC-7: Red merge checks");
  }

  @Test
  void whenTheBranchNamesOneTaskThatIsNotOpenThenTheFallbackTakesTheNoteAndNoTaskIsCreated() {
    FakeBoard board = new FakeBoard(Map.of("In Progress", "ABC-3 - a", "To Do", "ABC-9 - c"));

    assertThat(new TestRedMergeBuilder(repository).redMerge(board, Map.of(), "abc-7-s1"))
        .singleElement()
        .asString()
        .startsWith("ABC-3: Red merge checks");
  }

  @Test
  void whenTwoBranchesNameTwoTasksThenTheTaskOfTheLastBranchGetsTheNote() {
    FakeBoard board = new FakeBoard(Map.of("In Progress", "ABC-7 - b ABC-3 - a"));

    assertThat(
            new TestRedMergeBuilder(repository).redMerge(board, Map.of(), "abc-7-s1", "abc-3-s2"))
        .singleElement()
        .asString()
        .startsWith("ABC-3: Red merge checks");
  }
}
