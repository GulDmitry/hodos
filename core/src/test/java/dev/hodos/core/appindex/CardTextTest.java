package dev.hodos.core.appindex;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class CardTextTest {

  private final Card card =
      new Card(
          "shop#requirement:an-order-is-sent",
          "An order is sent",
          List.of("the cart holds an item"),
          List.of(
              new Step(
                  Binding.OPERATION,
                  "#operation:POST /orders/{id}/send",
                  "POST /orders/{id}/send",
                  Optional.of("#ui-state:order-sent"),
                  Optional.of("/orders/sent"),
                  Effect.OUTWARD,
                  "the buyer sends the order",
                  "the supplier receives it")),
          List.of("states.md#state:sent"));

  @Test
  void stepPrintsItsOperationEffectAndConfirmationBeforeItsProse() {
    assertThat(CardText.render(card))
        .isEqualTo(
            """
            # An order is sent
            id: shop#requirement:an-order-is-sent

            Preconditions:
            - the cart holds an item

            Steps:
            1. POST /orders/{id}/send · outward · confirm: human
               fallback: /orders/sent (order-sent)
               WHEN the buyer sends the order
               THEN the supplier receives it

            Expected: the supplier receives it

            States: states.md#state:sent
            """);
  }

  @Test
  void cardPastItsCapIsCutWithAContinuation() {
    String part = CardText.part(card, 60, 0);

    assertThat(part).startsWith("# An order is sent\n").contains("\ncontinuation: ");
    assertThat(part).doesNotContain("States:");
  }

  @Test
  void expectedLineIsTheLastNonBlankThenOfTheSteps() {
    Step first = step("it is held");
    Step second = step("it is sent");
    Step blank = step("");

    assertThat(
            CardText.render(
                new Card(
                    "shop#requirement:x",
                    "X",
                    List.of(),
                    List.of(first, second, blank),
                    List.of())))
        .contains("\nExpected: it is sent\n");
  }

  private static Step step(String then) {
    return new Step(
        Binding.OPERATION,
        "#operation:POST /x",
        "POST /x",
        Optional.empty(),
        Optional.empty(),
        Effect.WRITE,
        "",
        then);
  }
}
