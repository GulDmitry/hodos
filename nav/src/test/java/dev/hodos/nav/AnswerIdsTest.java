package dev.hodos.nav;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class AnswerIdsTest {

  @Test
  void answerNamingHeldIdKeepsItThoughAnotherRequirementIsTitledLikeItsTail() {
    AnswerIds ids =
        new AnswerIds(
            new TestCorpusBuilder()
                .requirement(TestCorpusBuilder.SPEC, "other#requirement:x", "Links resolve", 5, 6)
                .corpus(Optional.empty(), 8000));

    assertThat(ids.resolve("check#requirement:links-resolve"))
        .isEqualTo("check#requirement:links-resolve");
  }

  @Test
  void answerNamingRequirementTitleGivesThatRequirementsId() {
    AnswerIds ids =
        new AnswerIds(
            new TestCorpusBuilder()
                .requirement(
                    TestCorpusBuilder.SPEC,
                    "check#requirement:press-log",
                    "The press-log rolls",
                    5,
                    6)
                .corpus(Optional.empty(), 8000));

    assertThat(ids.resolve("the press log  rolls")).isEqualTo("check#requirement:press-log");
  }

  @Test
  void answerNamingTitleOnlyNodeOfAnotherKindCarriesStaysAsWritten() {
    AnswerIds ids =
        new AnswerIds(new TestCorpusBuilder().capability("Rule").corpus(Optional.empty(), 8000));

    assertThat(ids.resolve("rule")).isEqualTo("rule");
  }
}
