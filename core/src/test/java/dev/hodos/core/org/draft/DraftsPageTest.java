package dev.hodos.core.org.draft;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.port.DraftJudge;
import dev.hodos.core.port.FakeSpecFormat;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class DraftsPageTest {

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
