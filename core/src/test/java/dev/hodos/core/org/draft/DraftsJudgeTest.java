package dev.hodos.core.org.draft;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.port.DraftJudge;
import dev.hodos.core.port.FakeSpecFormat;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DraftsJudgeTest {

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
    assertThat(result.refused()).extracting(Drafts.Refusal::requirement).containsExactly("Second");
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
