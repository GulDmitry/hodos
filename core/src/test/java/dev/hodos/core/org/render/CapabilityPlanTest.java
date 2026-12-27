package dev.hodos.core.org.render;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class CapabilityPlanTest {

  private final TestLimitsBuilder limits = new TestLimitsBuilder();

  private final TestFactsBuilder builder = new TestFactsBuilder();

  @Test
  void capabilityPastItsPageBudgetSplitsByAggregate() {
    List<Fact> both =
        Stream.concat(builder.facts("Order", 5).stream(), builder.facts("Invoice", 5).stream())
            .toList();

    List<Capability> plan = new CapabilityPlan(new Limits(18, 400, 1000, 20)).plan(both);

    assertThat(plan).extracting(Capability::name).containsExactly("invoice", "order");
    assertThat(plan).allSatisfy(capability -> assertThat(capability.facts()).hasSize(5));
  }

  @Test
  void aggregatePastItsPageBudgetBecomesNumberedCapabilities() {
    List<Capability> plan =
        new CapabilityPlan(new Limits(12, 400, 1000, 20)).plan(builder.facts("Order", 12));

    assertThat(plan).extracting(Capability::name).startsWith("order", "order-2");
    assertThat(plan.stream().mapToInt(capability -> capability.facts().size()).sum()).isEqualTo(12);
  }

  @Test
  void factNamingNoEntityIsInTheGeneralCapability() {
    List<Capability> plan = new CapabilityPlan(limits.roomy()).plan(builder.facts("", 2));

    assertThat(plan)
        .singleElement()
        .satisfies(capability -> assertThat(capability.name()).isEqualTo(CapabilityPlan.GENERAL));
  }

  @Test
  void aggregateOfOneFactOverTheBudgetIsStillOnePage() {
    List<Capability> plan =
        new CapabilityPlan(new Limits(5, 400, 1000, 20)).plan(builder.facts("Order", 1));

    assertThat(plan).singleElement().satisfies(each -> assertThat(each.facts()).hasSize(1));
  }

  @Test
  void aggregateFillingItsPageBudgetExactlyStaysOnOnePage() {
    List<Capability> plan =
        new CapabilityPlan(new Limits(12, 400, 1000, 20)).plan(builder.facts("Order", 3));

    assertThat(plan).singleElement().satisfies(each -> assertThat(each.facts()).hasSize(3));
  }
}
