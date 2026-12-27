package dev.hodos.core.org.draft;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.port.DraftJudge;
import dev.hodos.core.port.FakeSpecFormat;
import dev.hodos.core.port.Model;
import dev.hodos.core.port.Turn;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class DraftsTest {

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
}
