package dev.hodos.nav;

import dev.hodos.core.config.NavLimits;
import dev.hodos.core.config.Spending;
import dev.hodos.core.port.Turn;
import java.time.Instant;
import java.time.InstantSource;
import java.util.List;
import java.util.OptionalDouble;

final class TestBenchBuilder {

  private List<Turn> turns = List.of();
  private Spending spending =
      new Spending(
          OptionalDouble.empty(),
          OptionalDouble.empty(),
          OptionalDouble.empty(),
          OptionalDouble.empty());

  TestBenchBuilder turns(Turn... answered) {
    turns = List.of(answered);
    return this;
  }

  TestBenchBuilder spending(Spending value) {
    spending = value;
    return this;
  }

  Bench build() {
    return new Bench(
        new Spend(new FakeModel(turns), spending),
        new NavLimits(12, 40_000, 600),
        InstantSource.fixed(Instant.EPOCH));
  }
}
