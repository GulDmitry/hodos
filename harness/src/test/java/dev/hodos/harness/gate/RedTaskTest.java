package dev.hodos.harness.gate;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.harness.fake.FakeBoard;
import dev.hodos.harness.fake.FakeClock;
import dev.hodos.harness.fake.FakeRepo;
import dev.hodos.harness.fake.FakeScriptedPrograms;
import dev.hodos.harness.fake.TestPortsBuilder;
import dev.hodos.harness.port.Outcome;
import dev.hodos.harness.wiring.TestContextBuilder;
import java.io.StringWriter;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RedTaskTest {

  private static final String RANGE = "log --format=%h%x09%s @{upstream}..HEAD";
  private static final String HEAD_ONLY = "log --format=%h%x09%s -1";

  @TempDir private Path repository;
  private final StringWriter terminal = new StringWriter();
  private final FakeClock clock = new FakeClock(Instant.parse("2026-01-05T08:00:00Z"));

  private List<String> redEndGate(FakeBoard board, Map<String, Outcome> git) {
    new Suites(
            new TestContextBuilder(repository)
                .ports(
                    new TestPortsBuilder()
                        .programs(
                            new FakeScriptedPrograms(
                                Map.of(
                                    repository.resolve("gradlew") + " gate",
                                    new Outcome(1, "", "", false)),
                                clock,
                                Duration.ZERO))
                        .repo(FakeRepo.scripted("0000000", "release", List.of(), git))
                        .board(board)
                        .clock(clock)
                        .build())
                .build(terminal))
        .run("End gate", repository, List.of("gate"));
    return board.notes();
  }

  @Test
  void whenTheHeadIsAFixupWhoseTargetATaskNamesThenThatTaskGetsTheNoteAndTheFirstListedGetsNone() {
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

    List<String> notes = redEndGate(board, git);

    assertThat(notes).hasSize(1);
    assertThat(notes.get(0)).startsWith("ABC-7: Red end gate");
  }

  @Test
  void whenTheHeadIsNoFixupAndATaskNamesItsShortHashThenThatTaskGetsTheNote() {
    FakeBoard board =
        new FakeBoard(
            Map.of("In Progress", "ABC-3 - other ABC-7 - owner"),
            Map.of("ABC-7", "a commit abc1234 landed"));
    Map<String, Outcome> git =
        Map.of(RANGE, new Outcome(0, "abc1234\tA plain commit\n", "", false));

    List<String> notes = redEndGate(board, git);

    assertThat(notes).hasSize(1);
    assertThat(notes.get(0)).startsWith("ABC-7: Red end gate");
  }

  @Test
  void whenNoNotesNameACommitOfTheGroupThenTheNewestInProgressTaskElseTheFirstOpenOneGetsTheNote() {
    Map<String, Outcome> git =
        Map.of(RANGE, new Outcome(0, "abc1234\tfixup! A target\n", "", false));

    List<String> inProgress =
        redEndGate(
            new FakeBoard(Map.of("In Progress", "ABC-3 - a ABC-7 - b", "To Do", "ABC-9 - c")), git);
    List<String> toDo =
        redEndGate(new FakeBoard(Map.of("In Progress", "", "To Do", "ABC-9 - c ABC-11 - d")), git);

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

    assertThat(redEndGate(board, git)).singleElement().asString().startsWith("ABC-7: Red");
  }
}
