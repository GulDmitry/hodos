package dev.hodos.core.appindex;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.page.Tokens;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class TaskLinesTest {

  @Test
  void appIndexHoldsOneLineTheCardSortedById() {
    Step read =
        new Step(
            Binding.OPERATION,
            "#operation:GET /orders",
            "GET /orders",
            Optional.empty(),
            Optional.empty(),
            Effect.READ,
            "",
            "");
    Step delete =
        new Step(
            Binding.OPERATION,
            "#operation:DELETE /carts/{id}",
            "DELETE /carts/{id}",
            Optional.empty(),
            Optional.empty(),
            Effect.IRREVERSIBLE,
            "",
            "");

    String lines =
        TaskLines.render(
            new AppIndex(
                List.of(
                    new Card(
                        "shop#requirement:orders-are-listed",
                        "Orders are listed",
                        List.of(),
                        List.of(read),
                        List.of()),
                    new Card(
                        "shop#requirement:a-cart-is-dropped",
                        "A cart is dropped",
                        List.of(),
                        List.of(read, delete),
                        List.of()))));

    assertThat(lines.lines())
        .containsExactly(
            "shop#requirement:a-cart-is-dropped · A cart is dropped · irreversible",
            "shop#requirement:orders-are-listed · Orders are listed · read");
  }

  @Test
  void aTitleLongerThanTheLineBudgetIsCutToIt() {
    Card card =
        new Card("shop#requirement:long", "word ".repeat(200), List.of(), List.of(), List.of());

    String line = TaskLines.render(new AppIndex(List.of(card))).strip();

    assertThat(Tokens.of(line)).isEqualTo(100);
    assertThat(line).startsWith("shop#requirement:long · word word").endsWith(" · read");
  }
}
