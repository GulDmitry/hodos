package dev.hodos.core.org.render;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class CapabilityLinksTest {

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
