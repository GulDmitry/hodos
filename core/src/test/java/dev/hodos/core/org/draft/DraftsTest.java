package dev.hodos.core.org.draft;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.model.Finding;
import dev.hodos.core.nav.Turn;
import dev.hodos.core.port.DraftJudge;
import dev.hodos.core.port.Model;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class DraftsTest {

  private static final DraftRequest REQUEST =
      new DraftRequest(
          "orders", "| `op:get-orders` |", List.of(), List.of(), List.of(), List.of(), 500);

  private static Model answering(String text) {
    return (_, _) -> new Turn(text, List.of(), 0, 0);
  }

  private static String requirement(String name, String sentence, String cites) {
    return "### Requirement: "
        + name
        + "\n"
        + sentence
        + "\nCites: "
        + cites
        + "\n\n#### Scenario: listed\n- **WHEN** a client asks\n- **THEN** the orders return\n";
  }

  private static DraftJudge reporting(String gate, String word) {
    return page -> {
      List<Finding> found = new ArrayList<>();
      String[] lines = page.split("\n", -1);
      for (int at = 0; at < lines.length; at++) {
        if (lines[at].contains(word)) {
          found.add(new Finding(gate, "draft.md", at + 1, "the line holds " + word));
        }
      }
      return found;
    };
  }

  @Test
  void draftCitingAFactTheGraphLacksIsRefusedNamingTheGate() {
    String answer = requirement("List", "The system SHALL list orders.", "`op:missing`");

    Drafts.Result result =
        new Drafts(answering(answer), reporting("evidence", "op:missing")).draft(REQUEST);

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
            300);
    List<Integer> asked = new ArrayList<>();
    Model sequence =
        (_, _) -> {
          asked.add(asked.size());
          return new Turn(
              requirement("Part" + asked.size(), "The system SHALL list orders.", "`op:a`"),
              List.of(),
              0,
              0);
        };

    Drafts.Result result =
        new Drafts(sequence, reporting("evidence", "op:missing")).draft(oversized);

    assertThat(asked).hasSize(2);
    assertThat(result.kept())
        .extracting(Drafts.Requirement::name)
        .containsExactly("Part1", "Part2");
  }

  @Test
  void bodyNamingAnOperationNoCitedFactHoldsIsRefusedByTheCitationGateBeforeTheJudge() {
    String answer =
        requirement(
                "Kept",
                "The system SHALL list orders at `GET /orders`.",
                "`#operation:GET /orders`")
            + requirement(
                "Invented",
                "The system SHALL cancel an order at `DELETE /orders`.",
                "`#operation:GET /orders`");
    List<String> judged = new ArrayList<>();
    DraftJudge recording =
        page -> {
          judged.add(page);
          return List.of();
        };

    Drafts.Result result = new Drafts(answering(answer), recording).draft(REQUEST);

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
  void findingRefusesOnlyTheRequirementWhoseLinesHoldIt() {
    String answer =
        requirement("First", "The system SHALL list orders.", "`op:get-orders`")
            + requirement("Second", "The system SHALL count orders.", "`op:missing`")
            + requirement("Third", "The system SHALL show orders.", "`op:get-orders`");

    Drafts.Result result =
        new Drafts(answering(answer), reporting("evidence", "op:missing")).draft(REQUEST);

    assertThat(result.kept())
        .extracting(Drafts.Requirement::name)
        .containsExactly("First", "Third");
    assertThat(result.refused()).extracting(Drafts.Refusal::requirement).containsExactly("Second");
  }

  @Test
  void acceptedDraftIsWrittenBesideTheFactPageUnderTheMarker() {
    String answer = requirement("List", "The system SHALL list orders.", "`op:get-orders`");
    List<String> judged = new ArrayList<>();
    DraftJudge judge =
        page -> {
          judged.add(page);
          return List.of();
        };

    Drafts.Result result = new Drafts(answering(answer), judge).draft(REQUEST);

    assertThat(result.page("orders"))
        .contains(
            "### Requirement: List\n<!-- hodos:draft -->\n<!-- hodos:cites `op:get-orders` -->")
        .contains("The system SHALL list orders.");
    assertThat(judged).singleElement().asString().doesNotContain("hodos:draft");
  }

  @Test
  void draftRestatingAnExistingRequirementIsRefusedNamingItsGate() {
    String answer = requirement("List Orders", "The system SHALL list orders.", "`op:get-orders`");

    Drafts.Result result =
        new Drafts(answering(answer), reporting("duplicates", "List Orders")).draft(REQUEST);

    assertThat(result.refused())
        .singleElement()
        .extracting(Drafts.Refusal::gate)
        .isEqualTo("duplicates");
  }
}
