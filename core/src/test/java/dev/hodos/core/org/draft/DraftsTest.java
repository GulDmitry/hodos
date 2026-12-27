package dev.hodos.core.org.draft;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.port.DraftJudge;
import dev.hodos.core.port.FakeSpecFormat;
import dev.hodos.core.port.Model;
import dev.hodos.core.port.Turn;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DraftsTest {

  @Test
  void factPagePastTheTokenCapIsAskedInPartsAndEveryPartsLinesAreDrafted() {
    String filler = " " + "x".repeat(400);
    DraftRequest oversized =
        new DraftRequest(
            "orders",
            "- `op:a`"
                + filler
                + "\n- `op:b`"
                + filler
                + "\n- `op:c`"
                + filler
                + "\n- `op:d`"
                + filler,
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            300,
            new FakeSpecFormat("### Requirement:"));
    List<Integer> asked = new ArrayList<>();
    Model sequence =
        (_, _) -> {
          asked.add(asked.size());
          return new Turn(
              new TestDraftBuilder()
                  .requirement("Part" + asked.size(), "The system SHALL list orders.", "`op:a`")
                  .build(),
              List.of(),
              0,
              0);
        };

    Drafts.Result result =
        new Drafts(
                sequence,
                new FakeReport("evidence", "op:missing"),
                new FakeSpecFormat("### Requirement:"))
            .draft(oversized);

    assertThat(asked).hasSize(2);
    assertThat(result.kept())
        .extracting(Drafts.Requirement::name)
        .containsExactly("Part1", "Part2");
  }

  @Test
  void whenDraftIsParsedThenItsRequirementsComeFromTheSpecFormat() {
    String answer =
        """
        ## Need: Listed
        The system SHALL list.
        Cites: `op:get-orders`

        ### Requirement: Heading Of Another Format
        Cites: `op:get-orders`
        """;

    Drafts.Result result =
        new Drafts(
                new FakeAnswer(answer),
                new FakeReport("evidence", "nothing"),
                new FakeSpecFormat("## Need:"))
            .draft(new TestDraftBuilder().request());

    assertThat(result.kept()).extracting(Drafts.Requirement::name).containsExactly("Listed");
    assertThat(result.page("orders"))
        .contains("## Need: Listed")
        .doesNotContain("### Requirement: Listed");
  }

  @Nested
  class Refusals {

    @Test
    void draftCitingOneFactTheGraphLacksIsRefusedNamingTheGate() {
      String answer =
          new TestDraftBuilder()
              .requirement("List", "The system SHALL list orders.", "`op:missing`")
              .build();

      Drafts.Result result =
          new Drafts(
                  new FakeAnswer(answer),
                  new FakeReport("evidence", "op:missing"),
                  new FakeSpecFormat("### Requirement:"))
              .draft(new TestDraftBuilder().request());

      assertThat(result.kept()).isEmpty();
      assertThat(result.refused())
          .singleElement()
          .satisfies(refusal -> {
            assertThat(refusal.gate()).isEqualTo("evidence");
            assertThat(refusal.text()).contains("`List`", "`evidence`");
          });
    }

    @Test
    void bodyNamingAnOperationNoCitedFactHoldsIsRefusedByTheCitationGateBeforeTheJudge() {
      String answer =
          new TestDraftBuilder()
              .requirement(
                  "Kept",
                  "The system SHALL list orders at `GET /orders`.",
                  "`#operation:GET /orders`")
              .requirement(
                  "Invented",
                  "The system SHALL cancel an order at `DELETE /orders`.",
                  "`#operation:GET /orders`")
              .build();
      List<String> judged = new ArrayList<>();
      DraftJudge recording =
          page -> {
            judged.add(page);
            return List.of();
          };

      Drafts.Result result =
          new Drafts(new FakeAnswer(answer), recording, new FakeSpecFormat("### Requirement:"))
              .draft(new TestDraftBuilder().request());

      assertThat(result.kept()).extracting(Drafts.Requirement::name).containsExactly("Kept");
      assertThat(result.refused())
          .singleElement()
          .satisfies(refusal -> {
            assertThat(refusal.requirement()).isEqualTo("Invented");
            assertThat(refusal.gate()).isEqualTo("citation");
            assertThat(refusal.text()).contains("`DELETE /orders`");
          });
      assertThat(judged).singleElement().asString().contains("Kept").doesNotContain("Invented");
    }

    @Test
    void draftRestatingAnExistingRequirementIsRefusedNamingItsGate() {
      String answer =
          new TestDraftBuilder()
              .requirement("List Orders", "The system SHALL list orders.", "`op:get-orders`")
              .build();

      Drafts.Result result =
          new Drafts(
                  new FakeAnswer(answer),
                  new FakeReport("duplicates", "List Orders"),
                  new FakeSpecFormat("### Requirement:"))
              .draft(new TestDraftBuilder().request());

      assertThat(result.refused())
          .singleElement()
          .extracting(Drafts.Refusal::gate)
          .isEqualTo("duplicates");
    }

    @Test
    void bodyNamingOneCitedEntityByItsLastSegmentIsKeptAndAnUncitedNameIsStillRefused() {
      String answer =
          new TestDraftBuilder()
              .requirement(
                  "Place",
                  "The system SHALL store each `Order` and its `order.total`.",
                  "`#entity:jpa:com.acme.Order` `#field:jpa:com.acme.order.total`")
              .requirement(
                  "Cancel",
                  "The system SHALL cancel each `Order` through `Refund`.",
                  "`#entity:jpa:com.acme.Order`")
              .build();

      Drafts.Result result =
          new Drafts(
                  new FakeAnswer(answer),
                  new FakeReport("evidence", "nothing"),
                  new FakeSpecFormat("### Requirement:"))
              .draft(new TestDraftBuilder().request());

      assertThat(result.kept()).extracting(Drafts.Requirement::name).containsExactly("Place");
      assertThat(result.refused())
          .singleElement()
          .satisfies(refusal -> {
            assertThat(refusal.gate()).isEqualTo("citation");
            assertThat(refusal.reason()).contains("`Refund`");
          });
    }
  }

  @Nested
  class Findings {

    @Test
    void findingRefusesOnlyTheRequirementWhoseLinesHoldIt() {
      String answer =
          new TestDraftBuilder()
              .requirement("First", "The system SHALL list orders.", "`op:get-orders`")
              .requirement("Second", "The system SHALL count orders.", "`op:missing`")
              .requirement("Third", "The system SHALL show orders.", "`op:get-orders`")
              .build();

      Drafts.Result result =
          new Drafts(
                  new FakeAnswer(answer),
                  new FakeReport("evidence", "op:missing"),
                  new FakeSpecFormat("### Requirement:"))
              .draft(new TestDraftBuilder().request());

      assertThat(result.kept())
          .extracting(Drafts.Requirement::name)
          .containsExactly("First", "Third");
      assertThat(result.refused())
          .extracting(Drafts.Refusal::requirement)
          .containsExactly("Second");
    }

    @ParameterizedTest
    @CsvSource({"3,First", "10,First", "11,Second", "18,Second", "19,Third", "99,Third"})
    void findingOnOneLineOfTheJudgedPageRefusesTheRequirementHoldingThatLine(
        int line, String refused) {
      String answer =
          new TestDraftBuilder()
              .requirement("First", "The system SHALL list orders.", "`op:get-orders`")
              .requirement("Second", "The system SHALL count orders.", "`op:get-orders`")
              .requirement("Third", "The system SHALL show orders.", "`op:get-orders`")
              .build();
      DraftJudge judge =
          _ -> List.of(new Finding("evidence", "draft.md", line, "unsupported", false));

      Drafts.Result result =
          new Drafts(new FakeAnswer(answer), judge, new FakeSpecFormat("### Requirement:"))
              .draft(new TestDraftBuilder().request());

      assertThat(result.refused()).extracting(Drafts.Refusal::requirement).containsExactly(refused);
    }

    @Test
    void findingAboveEveryRequirementRefusesNone() {
      String answer =
          new TestDraftBuilder()
              .requirement("First", "The system SHALL list orders.", "`op:get-orders`")
              .build();
      DraftJudge judge = _ -> List.of(new Finding("evidence", "draft.md", 2, "title", false));

      Drafts.Result result =
          new Drafts(new FakeAnswer(answer), judge, new FakeSpecFormat("### Requirement:"))
              .draft(new TestDraftBuilder().request());

      assertThat(result.refused()).isEmpty();
    }
  }

  @Nested
  class Written {

    @Test
    void acceptedDraftIsWrittenBesideTheFactPageUnderTheMarker() {
      String answer =
          new TestDraftBuilder()
              .requirement("List", "The system SHALL list orders.", "`op:get-orders`")
              .build();
      List<String> judged = new ArrayList<>();
      DraftJudge judge =
          page -> {
            judged.add(page);
            return List.of();
          };

      Drafts.Result result =
          new Drafts(new FakeAnswer(answer), judge, new FakeSpecFormat("### Requirement:"))
              .draft(new TestDraftBuilder().request());

      assertThat(result.page("orders"))
          .contains(
              "### Requirement: List\n<!-- hodos:draft -->\n<!-- hodos:cites `op:get-orders` -->")
          .contains("The system SHALL list orders.");
      assertThat(judged).singleElement().asString().doesNotContain("hodos:draft");
    }

    @Test
    void redraftKeepsTheAcceptedRequirementAndReplacesTheMarkedDrafts() {
      String answer =
          new TestDraftBuilder()
              .requirement("Fresh", "The system SHALL list orders.", "`op:get-orders`")
              .build();
      String existing =
          """
          # orders draft requirements

          ### Requirement: Kept
          Specifies: `get-orders`
          <!-- hodos:cites `op:get-orders` -->
          The system SHALL keep orders.

          ### Requirement: Stale
          <!-- hodos:draft -->
          <!-- hodos:cites `op:get-orders` -->
          The system SHALL drop orders.
          """;

      Drafts.Result result =
          new Drafts(
                  new FakeAnswer(answer),
                  new FakeReport("evidence", "nothing"),
                  new FakeSpecFormat("### Requirement:"))
              .draft(new TestDraftBuilder().request());

      assertThat(result.page("orders", existing))
          .contains("Specifies: `get-orders`", "### Requirement: Fresh")
          .doesNotContain("Stale");
    }

    @Test
    void textTheModelWritesBeforeItsFirstRequirementIsNotDraft() {
      String answer =
          "Here are the requirements:\n"
              + new TestDraftBuilder()
                  .requirement("List", "The system SHALL list orders.", "`op:get-orders`")
                  .build();

      Drafts.Result result =
          new Drafts(
                  new FakeAnswer(answer),
                  new FakeReport("evidence", "nothing"),
                  new FakeSpecFormat("### Requirement:"))
              .draft(new TestDraftBuilder().request());

      assertThat(result.kept()).extracting(Drafts.Requirement::name).containsExactly("List");
    }

    @Test
    void redraftKeepsNoTextBeforeTheFirstRequirementOfTheExistingPage() {
      Drafts.Result result =
          new Drafts.Result(List.of(), List.of(), new FakeSpecFormat("### Requirement:"));

      assertThat(result.page("orders", "Notes of the team\n\n### Requirement: Old\nbody\n"))
          .doesNotContain("Notes of the team")
          .contains("### Requirement: Old");
    }
  }
}
