package dev.hodos.core.org.render;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class CapabilityJoinTest {

  private final TestLimitsBuilder limits = new TestLimitsBuilder();

  private final TestFactsBuilder builder = new TestFactsBuilder();

  @Test
  void aggregateUnderTheFloorJoinsItsNeighbourWhileTheJoinedPageFits() {
    List<Fact> both =
        Stream.concat(builder.facts("Order", 1).stream(), builder.facts("Invoice", 1).stream())
            .toList();

    List<Capability> plan = new CapabilityPlan(limits.roomy()).plan(both);

    assertThat(plan)
        .singleElement()
        .satisfies(capability -> {
          assertThat(capability.name()).isEqualTo("invoice");
          assertThat(capability.facts()).hasSize(2);
        });
  }

  @Test
  void twoAggregatesAboveTheFloorStayApartAlthoughTheirJoinFits() {
    List<Fact> both =
        Stream.concat(builder.facts("Aaa", 3).stream(), builder.facts("Bbb", 3).stream()).toList();

    List<Capability> plan = new CapabilityPlan(new Limits(40, 400, 1000, 20)).plan(both);

    assertThat(plan).extracting(Capability::name).containsExactly("aaa", "bbb");
  }

  @Test
  void aggregateExactlyAtTheFloorIsNoSmallNeighbour() {
    List<Fact> both =
        Stream.concat(builder.facts("Aaa", 1).stream(), builder.facts("Bbb", 1).stream()).toList();

    List<Capability> plan = new CapabilityPlan(new Limits(40, 400, 1000, 20)).plan(both);

    assertThat(plan).extracting(Capability::name).containsExactly("aaa", "bbb");
  }

  @Test
  void smallAggregateFirstJoinsOneLargerOneThatFits() {
    List<Fact> both =
        Stream.concat(builder.facts("Aaa", 1).stream(), builder.facts("Bbb", 6).stream()).toList();

    List<Capability> plan = new CapabilityPlan(new Limits(44, 400, 1000, 20)).plan(both);

    assertThat(plan).singleElement().satisfies(each -> assertThat(each.facts()).hasSize(7));
  }

  @Test
  void smallAggregateLastJoinsOneLargerOneThatFits() {
    List<Fact> both =
        Stream.concat(builder.facts("Aaa", 6).stream(), builder.facts("Bbb", 1).stream()).toList();

    List<Capability> plan = new CapabilityPlan(new Limits(44, 400, 1000, 20)).plan(both);

    assertThat(plan).singleElement().satisfies(each -> assertThat(each.facts()).hasSize(7));
  }

  @Test
  void smallAggregateJoinsWhenTheJoinFillsThePageBudgetExactly() {
    List<Fact> both =
        Stream.concat(builder.facts("Aaa", 1).stream(), builder.facts("Bbb", 34).stream()).toList();

    List<Capability> plan = new CapabilityPlan(new Limits(44, 400, 1000, 20)).plan(both);

    assertThat(plan).singleElement().satisfies(each -> assertThat(each.facts()).hasSize(35));
  }

  @Test
  void smallAggregateStaysApartWhenTheJoinPassesThePageBudget() {
    List<Fact> both =
        Stream.concat(builder.facts("Aaa", 1).stream(), builder.facts("Bbb", 35).stream()).toList();

    List<Capability> plan = new CapabilityPlan(new Limits(44, 400, 1000, 20)).plan(both);

    assertThat(plan).extracting(Capability::name).containsExactly("aaa", "bbb");
  }
}
