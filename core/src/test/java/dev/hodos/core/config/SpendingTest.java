package dev.hodos.core.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.OptionalDouble;
import org.junit.jupiter.api.Test;

class SpendingTest {

  @Test
  void pricedCallCostsItsTokensAtThePricesPerMillion() {
    Spending spending =
        new Spending(
            OptionalDouble.of(3),
            OptionalDouble.of(15),
            OptionalDouble.empty(),
            OptionalDouble.empty());

    assertThat(spending.cost(1_000_000, 200_000)).hasValue(6.0);
  }

  @Test
  void callOfModelWithNoInputPriceHasUnknownCost() {
    Spending spending =
        new Spending(
            OptionalDouble.empty(),
            OptionalDouble.of(15),
            OptionalDouble.empty(),
            OptionalDouble.empty());

    assertThat(spending.cost(1_000_000, 200_000)).isEmpty();
  }

  @Test
  void callOfModelWithNoOutputPriceHasUnknownCost() {
    Spending spending =
        new Spending(
            OptionalDouble.of(3),
            OptionalDouble.empty(),
            OptionalDouble.empty(),
            OptionalDouble.empty());

    assertThat(spending.cost(1_000_000, 200_000)).isEmpty();
  }
}
