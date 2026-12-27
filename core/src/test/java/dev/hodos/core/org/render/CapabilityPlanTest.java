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

  @Test
  void linksOfOneHomeStayOnOnePageAndAnotherHomePastTheBudgetStartsOneNewPage() {
    List<Capability.Link> links =
        List.of(
            new Capability.Link("#entity:A", "business/a", "x"),
            new Capability.Link("#entity:B", "business/a", "x"),
            new Capability.Link("#entity:C", "business/b", "y"),
            new Capability.Link("#entity:D", "business/c", "z"));

    List<Capability> pages = new CapabilityPlan(new Limits(9, 400, 1000, 20)).named(links);

    assertThat(pages).extracting(page -> page.links().size()).containsExactly(3, 1);
  }

  @Test
  void linksOfTwoHomesFillingThePageBudgetExactlyStayOnOnePage() {
    List<Capability.Link> links =
        List.of(
            new Capability.Link("#entity:A", "business/a", "x"),
            new Capability.Link("#entity:C", "business/b", "y"));

    List<Capability> pages = new CapabilityPlan(new Limits(9, 400, 1000, 20)).named(links);

    assertThat(pages).singleElement().satisfies(page -> assertThat(page.links()).hasSize(2));
  }

  @Test
  void linksOfOneStoreButTwoCapabilitiesStartOneNewPageWhenThePageIsFull() {
    List<Capability.Link> links =
        List.of(
            new Capability.Link("#entity:A", "business/a", "x"),
            new Capability.Link("#entity:B", "business/a", "y"));

    List<Capability> pages = new CapabilityPlan(new Limits(8, 400, 1000, 20)).named(links);

    assertThat(pages).hasSize(2);
  }

  @Test
  void linksOfOneCapabilityNameButTwoStoresStartOneNewPageWhenThePageIsFull() {
    List<Capability.Link> links =
        List.of(
            new Capability.Link("#entity:A", "business/a", "x"),
            new Capability.Link("#entity:B", "business/b", "x"));

    List<Capability> pages = new CapabilityPlan(new Limits(8, 400, 1000, 20)).named(links);

    assertThat(pages).hasSize(2);
  }
}
