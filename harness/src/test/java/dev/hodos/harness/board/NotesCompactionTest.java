package dev.hodos.harness.board;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class NotesCompactionTest {

  @Test
  void whenNotesHoldTwoNextActionsAndOneDoneThenEveryKeeperStaysAndOnlyTheLastNextActionDoes() {
    List<String> notes =
        List.of(
            "Decided:",
            "- one choice",
            "  wrapped",
            "Next action: launch Stream 1.",
            "Measure later: run it, 5 min, decides the default.",
            "Done: Stream 1 abc123",
            "- Next action: (1) first part",
            "  that wraps",
            "BLOCKED: waits for the owner",
            "Next action: launch Stream 2.");

    List<String> kept = new NotesCompaction().compact(notes);

    assertThat(kept)
        .containsExactly(
            "Decided:",
            "- one choice",
            "  wrapped",
            "Measure later: run it, 5 min, decides the default.",
            "Done: Stream 1 abc123",
            "BLOCKED: waits for the owner",
            "Next action: launch Stream 2.");
  }

  @Test
  void whenNotesHoldDecidedBlocksThenOnlyTheirLinesAreTaken() {
    List<String> notes =
        List.of("Decided:", "- one", "Risks: none", "Decided (owner): two", "wrapped", "", "prose");

    assertThat(NotesCompaction.decided(notes))
        .containsExactly("Decided:", "- one", "Decided (owner): two", "wrapped");
  }

  @Test
  void whenOneProseParagraphFollowsOneSupersededNextActionThenItStays() {
    List<String> notes =
        List.of(
            "Next action: launch Stream 1.",
            "Stream 1 built (plan fixes, why): kept.",
            "TestNamesTest wrapped",
            "Done: Stream 1 abc",
            "Next action: launch Stream 2.");

    assertThat(new NotesCompaction().compact(notes))
        .containsExactly(
            "Stream 1 built (plan fixes, why): kept.",
            "TestNamesTest wrapped",
            "Done: Stream 1 abc",
            "Next action: launch Stream 2.");
  }

  @Test
  void whenOneLabelLineWithBracketsFollowsDecidedBulletsThenItIsNotDecided() {
    List<String> notes = List.of("Decided:", "- one", "Evidence (read today): a file");

    assertThat(NotesCompaction.decided(notes)).containsExactly("Decided:", "- one");
  }
}
