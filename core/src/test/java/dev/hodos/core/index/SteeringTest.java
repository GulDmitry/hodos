package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.page.Answer;
import dev.hodos.core.page.Capped;
import dev.hodos.core.page.Continuation;
import java.util.List;
import org.junit.jupiter.api.Test;

class SteeringTest {

  @Test
  void anEmptySearchSaysSoAndNamesRoute() {
    Answer answer = new Steering().steered(Verb.SEARCH, Answer.of(""));

    assertThat(answer.text()).startsWith("Nothing matched.").contains("`route`");
  }

  @Test
  void aWholeAnswerOfOneLineIsLeftAsItIs() {
    Answer answer =
        new Steering().steered(Verb.INDEX, Answer.of("check#requirement:gates Gates.\n"));

    assertThat(answer.text()).isEqualTo("check#requirement:gates Gates.\n");
  }

  @Test
  void aCutAnswerNamesItsContinuationAndTheNarrowerCall() {
    String cut =
        new Capped(20)
            .part(
                "check#requirement:gates requirement Gates read.\n".repeat(4),
                new Continuation("search", List.of("gates", ""), 0, "ab"));

    Answer answer = new Steering().steered(Verb.SEARCH, Answer.of(cut));

    assertThat(answer.text())
        .startsWith(cut)
        .endsWith("with `continue` set to the id above for the rest, or narrow it with `kind`.\n");
  }
}
