package dev.hodos.core.nav;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.port.Conversation;
import dev.hodos.core.port.Model;
import dev.hodos.core.port.Prompt;
import dev.hodos.core.port.Turn;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class KeptModelTest {

  private final List<Conversation> asked = new ArrayList<>();
  private final Model model =
      (conversation, _) -> {
        asked.add(conversation);
        return new Turn("abc-1", List.of(), 120, 7, 30, 40);
      };

  @Test
  void aSecondAskOfOneConversationCallsNoModelAndReturnsTheFiguresOfTheFirst() {
    FakeAnswers answers = new FakeAnswers();
    Conversation question = new Conversation("s", List.of(new Prompt("Which?")), List.of());
    Turn first = new KeptModel(model, answers, "m").next(question, Duration.ofMinutes(1));

    KeptModel again = new KeptModel(model, answers, "m");
    Turn second = again.next(question, Duration.ofMinutes(1));

    assertThat(asked).hasSize(1);
    assertThat(second).isEqualTo(first);
    assertThat(again.made()).isZero();
    assertThat(again.kept()).isEqualTo(1);
    assertThat(again.wasKept(second)).isTrue();
  }

  @Test
  void aChangedMessageOrAnotherModelNameIsAskedAgain() {
    FakeAnswers answers = new FakeAnswers();
    Conversation question = new Conversation("s", List.of(new Prompt("Which?")), List.of());
    Conversation changed = new Conversation("s", List.of(new Prompt("Which one?")), List.of());

    new KeptModel(model, answers, "m").next(question, Duration.ofMinutes(1));
    new KeptModel(model, answers, "m").next(changed, Duration.ofMinutes(1));
    new KeptModel(model, answers, "n").next(question, Duration.ofMinutes(1));

    assertThat(asked).hasSize(3);
  }

  @Test
  void aTurnTheModelMadeIsNotReportedAsKept() {
    KeptModel kept = new KeptModel(model, new FakeAnswers(), "m");

    Turn turn =
        kept.next(new Conversation("s", List.of(new Prompt("Which?")), List.of()), Duration.ZERO);

    assertThat(kept.wasKept(turn)).isFalse();
    assertThat(kept.made()).isEqualTo(1);
  }
}
