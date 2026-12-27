package dev.hodos.core.config;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.nav.Usage;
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

  @Test
  void cacheWrittenAndReadTokensAreBilledAtTheirWeightsBesideThePlainInput() {
    Spending spending =
        new Spending(
            OptionalDouble.of(3),
            OptionalDouble.of(15),
            OptionalDouble.empty(),
            OptionalDouble.empty(),
            OptionalDouble.of(1.25),
            OptionalDouble.of(0.5));

    assertThat(spending.billed(new Usage(1000, 0, 2000, 4000))).isEqualTo(5500.0);
  }

  @Test
  void callCostAddsTheBilledInputToTheOutputAtTheirPrices() {
    Spending spending =
        new Spending(
            OptionalDouble.of(2),
            OptionalDouble.of(10),
            OptionalDouble.empty(),
            OptionalDouble.empty(),
            OptionalDouble.of(1.5),
            OptionalDouble.of(0.5));

    assertThat(spending.cost(new Usage(1_000_000, 500_000, 1_000_000, 1_000_000))).hasValue(11.0);
  }
}
