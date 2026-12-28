package dev.hodos.nav;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.config.Spending;
import dev.hodos.core.nav.KeptModel;
import dev.hodos.core.port.Answers;
import dev.hodos.core.port.Conversation;
import dev.hodos.core.port.Turn;
import java.time.Duration;
import java.util.List;
import java.util.OptionalDouble;
import org.junit.jupiter.api.Test;

class SpendTest {

  @Test
  void runPastItsSpendCeilingEndsNamingTheCeiling() {
    Turn million = new Turn("", List.of(), 1_000_000, 0);
    Spend spend =
        new Spend(
            new FakeModel(List.of(million, million)),
            new Spending(
                OptionalDouble.of(3),
                OptionalDouble.of(15),
                OptionalDouble.empty(),
                OptionalDouble.of(5)));
    Conversation asked = new Conversation("", List.of(), List.of());
    spend.next(asked, Duration.ofMinutes(1));

    assertThatThrownBy(() -> spend.next(asked, Duration.ofMinutes(1)))
        .isInstanceOf(SpendException.class)
        .hasMessage("the run has cost 6.0000, past the key `nav.ceiling.run` of 5.0000");
  }

  @Test
  void callOfModelWithNoPriceLeavesTheCostUnknown() {
    Spend spend =
        new Spend(
            new FakeModel(List.of(new Turn("", List.of(), 1_000_000, 0))),
            new Spending(
                OptionalDouble.empty(),
                OptionalDouble.of(15),
                OptionalDouble.of(1),
                OptionalDouble.of(1)));

    spend.next(new Conversation("", List.of(), List.of()), Duration.ofMinutes(1));

    assertThat(spend.spent()).isEmpty();
  }

  @Test
  void callPastItsCeilingEndsNamingTheCallCeilingAndCountsInTheRunSpent() {
    Spend spend =
        new Spend(
            new FakeModel(List.of(new Turn("", List.of(), 1_000_000, 0))),
            new Spending(
                OptionalDouble.of(3),
                OptionalDouble.of(15),
                OptionalDouble.of(2),
                OptionalDouble.empty()));

    assertThatThrownBy(
            () -> spend.next(new Conversation("", List.of(), List.of()), Duration.ofMinutes(1)))
        .isInstanceOf(SpendException.class)
        .hasMessage("the call has cost 3.0000, past the key `nav.ceiling.call` of 2.0000");
    assertThat(spend.spent()).hasValue(3);
  }

  @Test
  void costReachingTheCeilingExactlyIsNotPastIt() {
    Spend spend =
        new Spend(
            new FakeModel(List.of(new Turn("", List.of(), 1_000_000, 0))),
            new Spending(
                OptionalDouble.of(3),
                OptionalDouble.of(15),
                OptionalDouble.of(3),
                OptionalDouble.of(3)));

    spend.next(new Conversation("", List.of(), List.of()), Duration.ofMinutes(1));

    assertThat(spend.past()).isEmpty();
  }

  @Test
  void keptAnswersAreNotChargedAgainstTheRunCeilingAndCountAsKeptCalls() {
    Turn million = new Turn("abc-1", List.of(), 1_000_000, 0);
    Spending spending =
        new Spending(
            OptionalDouble.of(3),
            OptionalDouble.of(15),
            OptionalDouble.empty(),
            OptionalDouble.of(5));
    Answers held = new FakeAnswers();
    Conversation asked = new Conversation("", List.of(), List.of());
    new KeptModel(new FakeModel(List.of(million)), held, "m").next(asked, Duration.ofMinutes(1));

    Spend again = new Spend(new KeptModel(new FakeModel(List.of()), held, "m"), spending);
    again.next(asked, Duration.ofMinutes(1));
    again.next(asked, Duration.ofMinutes(1));

    assertThat(again.spent()).isEmpty();
    assertThat(again.calls()).isEqualTo(new Calls(0, 2));
  }
}
