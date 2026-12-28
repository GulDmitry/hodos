package dev.hodos.nav;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Edge;
import dev.hodos.core.nav.Case;
import dev.hodos.core.nav.CaseClass;
import dev.hodos.core.nav.Origin;
import dev.hodos.core.port.Introduced;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class DrafterTest {

  @Test
  void archivedChangeModifyingOneRequirementAndAddingAnotherDraftsBothAsGoldMarkedDraft() {
    TestCorpusBuilder corpus =
        new TestCorpusBuilder(
            new TestChangesBuilder()
                .change("abc-42", "A reader stops at a bare folder.")
                .delta("abc-42", "check#requirement:links-resolve", "Links resolve", Map.of())
                .delta(
                    "abc-42",
                    "check#requirement:folders-resolve",
                    "Folders resolve",
                    Map.of(Edge.DECLARES, "true")));

    List<Case> drafted =
        new Drafter(_ -> Optional.of(new Introduced("c0ffee", Optional.of("bead"))))
            .draft(corpus.tree());

    assertThat(drafted)
        .containsExactly(
            new Case(
                "abc-42",
                "A reader stops at a bare folder.",
                List.of("check#requirement:folders-resolve", "check#requirement:links-resolve"),
                CaseClass.SEVERAL,
                Optional.of(Drafter.OWES),
                Optional.empty(),
                new Origin(Optional.empty(), Optional.of("c0ffee"), true)));
  }

  @Test
  void changeOnlyModifyingItsGoldPinsTheCommitBeforeIt() {
    TestCorpusBuilder corpus =
        new TestCorpusBuilder(
            new TestChangesBuilder()
                .change("abc-42", "A reader stops at a bare folder.")
                .delta("abc-42", "check#requirement:links-resolve", "Links resolve", Map.of()));

    List<Case> drafted =
        new Drafter(_ -> Optional.of(new Introduced("c0ffee", Optional.of("bead"))))
            .draft(corpus.tree());

    assertThat(drafted)
        .extracting(each -> each.origin().commit())
        .containsExactly(Optional.of("bead"));
  }

  @Test
  void changeOnlyRenamingItsGoldPinsItsOwnCommitWhereTheNewIdExists() {
    TestCorpusBuilder corpus =
        new TestCorpusBuilder(
            new TestChangesBuilder()
                .change("abc-42", "A reader stops at a bare folder.")
                .delta(
                    "abc-42",
                    "check#requirement:links-resolve",
                    "Links resolve",
                    Map.of(Edge.RENAMED_FROM, "check#requirement:paths-resolve")));

    List<Case> drafted =
        new Drafter(_ -> Optional.of(new Introduced("c0ffee", Optional.of("bead"))))
            .draft(corpus.tree());

    assertThat(drafted)
        .extracting(each -> each.origin().commit())
        .containsExactly(Optional.of("c0ffee"));
  }

  @Test
  void proposalQuotingTheOldTitleOfRenamedRequirementDraftsTaskWithoutIt() {
    TestCorpusBuilder corpus =
        new TestCorpusBuilder(
                new TestChangesBuilder()
                    .change("abc-42", "Paths resolve becomes clearer for a reader.")
                    .delta(
                        "abc-42",
                        "check#requirement:links-resolve",
                        "Links resolve",
                        Map.of(Edge.RENAMED_FROM, "check#requirement:paths-resolve")))
            .requirement(
                TestCorpusBuilder.SPEC, "check#requirement:paths-resolve", "Paths resolve", 1, 1);

    assertThat(new Drafter(_ -> Optional.empty()).draft(corpus.tree()))
        .extracting(Case::task)
        .containsExactly("becomes clearer for a reader.");
  }

  @Test
  void proposalQuotingTheOldIdOfRenamedRequirementMissingFromTheTreeDraftsTaskWithoutIt() {
    TestCorpusBuilder corpus =
        new TestCorpusBuilder(
            new TestChangesBuilder()
                .change("abc-42", "check#requirement:paths-resolve becomes clearer for a reader.")
                .delta(
                    "abc-42",
                    "check#requirement:links-resolve",
                    "Links resolve",
                    Map.of(Edge.RENAMED_FROM, "check#requirement:paths-resolve")));

    assertThat(new Drafter(_ -> Optional.empty()).draft(corpus.tree()))
        .extracting(Case::task)
        .containsExactly("becomes clearer for a reader.");
  }

  @Test
  void proposalQuotingTheTitleOfTouchedRequirementDraftsTaskWithoutIt() {
    TestCorpusBuilder corpus =
        new TestCorpusBuilder(
            new TestChangesBuilder()
                .change(
                    "abc-42", "Links resolve fails on a bare folder, so a reader stops. Then more.")
                .delta("abc-42", "check#requirement:links-resolve", "Links resolve", Map.of()));

    List<Case> drafted = new Drafter(_ -> Optional.empty()).draft(corpus.tree());

    assertThat(drafted)
        .extracting(Case::task)
        .containsExactly("fails on a bare folder, so a reader stops.");
  }

  @Test
  void changeTouchingNoRequirementDraftsNoCase() {
    TestCorpusBuilder corpus =
        new TestCorpusBuilder(new TestChangesBuilder().change("abc-42", "A reader stops."));

    assertThat(new Drafter(_ -> Optional.empty()).draft(corpus.tree())).isEmpty();
  }

  @Test
  void changeNotYetArchivedDraftsNoCase() {
    TestCorpusBuilder corpus =
        new TestCorpusBuilder(
            new TestChangesBuilder()
                .proposal("abc-42", "A reader stops at a bare folder.", Map.of())
                .delta("abc-42", "check#requirement:links-resolve", "Links resolve", Map.of()));

    assertThat(new Drafter(_ -> Optional.empty()).draft(corpus.tree())).isEmpty();
  }

  @Test
  void requirementTheChangeRemovedIsNoGold() {
    TestCorpusBuilder corpus =
        new TestCorpusBuilder(
            new TestChangesBuilder()
                .change("abc-42", "A reader stops at a bare folder.")
                .delta("abc-42", "check#requirement:links-resolve", "Links resolve", Map.of())
                .delta(
                    "abc-42",
                    "check#requirement:folders-resolve",
                    "Folders resolve",
                    Map.of(Edge.REMOVES, "true")));

    assertThat(new Drafter(_ -> Optional.empty()).draft(corpus.tree()))
        .extracting(Case::gold)
        .containsExactly(List.of("check#requirement:links-resolve"));
  }

  @Test
  void twoArchivedChangesEachDraftOnlyTheRequirementsTheyTouched() {
    TestCorpusBuilder corpus =
        new TestCorpusBuilder(
            new TestChangesBuilder()
                .change("abc-41", "A reader stops at a broken anchor.")
                .delta("abc-41", "check#requirement:anchors-resolve", "Anchors resolve", Map.of())
                .change("abc-42", "A reader stops at a bare folder.")
                .delta("abc-42", "check#requirement:links-resolve", "Links resolve", Map.of()));

    assertThat(new Drafter(_ -> Optional.empty()).draft(corpus.tree()))
        .extracting(Case::gold)
        .containsExactly(
            List.of("check#requirement:anchors-resolve"),
            List.of("check#requirement:links-resolve"));
  }
}
