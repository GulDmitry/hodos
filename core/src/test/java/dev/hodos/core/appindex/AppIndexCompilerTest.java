package dev.hodos.core.appindex;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.config.AppIndexSettings;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class AppIndexCompilerTest {

  private final AppIndexCompiler compiler =
      new AppIndexCompiler(new Effects(AppIndexSettings.defaults()));

  @Test
  void requirementNamingTwoOperationsGivesOneCardWithTwoStepsInSourceOrder() {
    AppIndex index =
        compiler.compile(
            new TestAppGraphBuilder()
                .operation("POST /orders")
                .operation("POST /carts")
                .requirement("An order is placed", 10, 20)
                .names(11, "#operation:POST /orders")
                .names(12, "#operation:POST /carts")
                .build());

    assertThat(index.cards()).hasSize(1);
    assertThat(index.cards().getFirst().steps())
        .extracting(Step::target)
        .containsExactly("POST /orders", "POST /carts");
  }

  @Test
  void scenarioNamingAnOperationAndAScreenBindsTheOperationAndKeepsTheRouteAsFallback() {
    AppIndex index =
        compiler.compile(
            new TestAppGraphBuilder()
                .operation("POST /orders")
                .screen("order-placed", "/orders/done")
                .requirement("An order is placed", 10, 20)
                .scenario("a placement", 12, "", "the buyer places the cart", "the order is placed")
                .names(13, "#operation:POST /orders")
                .names(14, "#ui-state:order-placed")
                .build());

    assertThat(index.cards().getFirst().steps())
        .containsExactly(
            new Step(
                Binding.OPERATION,
                "#operation:POST /orders",
                "POST /orders",
                Optional.of("#ui-state:order-placed"),
                Optional.of("/orders/done"),
                Effect.WRITE,
                "the buyer places the cart",
                "the order is placed"));
  }

  @Test
  void scenarioNamingOnlyAScreenGivesAUiStep() {
    AppIndex index =
        compiler.compile(
            new TestAppGraphBuilder()
                .screen("cart-empty", "/cart")
                .requirement("An empty cart is shown", 10, 20)
                .scenario("no item", 12, "", "the buyer opens the cart", "the page says so")
                .names(14, "#ui-state:cart-empty")
                .build());

    assertThat(index.cards().getFirst().steps())
        .extracting(Step::binding, Step::node, Step::target)
        .containsExactly(tuple(Binding.ROUTE, "#ui-state:cart-empty", "/cart"));
  }

  @Test
  void requirementNamingNoOperationGivesNoCard() {
    AppIndex index =
        compiler.compile(
            new TestAppGraphBuilder()
                .operation("POST /orders")
                .requirement("An order is placed", 10, 20)
                .requirement("A cart holds items", 30, 40)
                .names(31, "#operation:POST /orders")
                .requirement("Prices are shown", 50, 60)
                .build());

    assertThat(index.cards())
        .extracting(Card::id)
        .containsExactly("shop#requirement:a-cart-holds-items");
  }

  @Test
  void cardListsTheStatesItsClausesName() {
    AppIndex index =
        compiler.compile(
            new TestAppGraphBuilder()
                .operation("POST /orders/{id}/pay")
                .state("order", "open")
                .state("order", "paid")
                .state("order", "closed")
                .requirement("An order is paid", 10, 20)
                .scenario("a payment", 12, "the order is `open`", "the buyer pays", "it is `paid`")
                .names(13, "#operation:POST /orders/{id}/pay")
                .build());

    assertThat(index.cards().getFirst().states())
        .containsExactly("states.md#state:open", "states.md#state:paid");
    assertThat(index.cards().getFirst().preconditions()).containsExactly("the order is `open`");
  }
}
