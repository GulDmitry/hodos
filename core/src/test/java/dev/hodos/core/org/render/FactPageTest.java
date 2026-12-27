package dev.hodos.core.org.render;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.NodeKind;
import java.util.List;
import org.junit.jupiter.api.Test;

class FactPageTest {

  @Test
  void factPageHoldsOneRowOneFactSortedById() {
    Capability capability =
        new Capability(
            "order",
            List.of(
                new Fact(
                    "#operation:Place",
                    NodeKind.OPERATION,
                    "Place",
                    "shop/Place.code",
                    "",
                    "Order"),
                new Fact(
                    "#entity:Order",
                    NodeKind.ENTITY,
                    "Order",
                    "shop/Order.code",
                    "An order",
                    "Order"),
                new Fact(
                    "#operation:Cancel",
                    NodeKind.OPERATION,
                    "Cancel",
                    "shop/Cancel.code",
                    "",
                    "Order")),
            List.of());

    String page = new FactPage(400).render(capability);

    assertThat(page)
        .startsWith("# order facts\n\n3 facts read from code and contracts")
        .contains("## Entity", "## Operation")
        .containsSubsequence("`#operation:Cancel`", "`#operation:Place`")
        .contains("| `#entity:Order` | Order | `shop/Order.code` | An order |");
  }

  @Test
  void rowPastTheNodeBudgetIsCutWithItsIdKept() {
    Fact fact =
        new Fact(
            "#entity:Order",
            NodeKind.ENTITY,
            "Order",
            "shop/Order.code",
            "word ".repeat(100),
            "Order");

    String page = new FactPage(80).render(new Capability("order", List.of(fact), List.of()));

    assertThat(page.lines().filter(line -> line.contains("#entity:Order")))
        .singleElement()
        .satisfies(row -> assertThat(row).hasSizeLessThanOrEqualTo(80).endsWith("... |"));
  }

  @Test
  void rowWhoseIdAloneFillsTheBudgetKeepsItsIdAndLosesItsSummary() {
    Fact fact =
        new Fact("#entity:Order", NodeKind.ENTITY, "Order", "shop/Order.code", "An order", "Order");

    String page = new FactPage(10).render(new Capability("order", List.of(fact), List.of()));

    assertThat(page).contains("| `#entity:Order` | Order | `shop/Order.code` |  |");
  }

  @Test
  void factNamedByAnotherContextLinksToItsHome() {
    Capability capability =
        new Capability(
            "order",
            List.of(),
            List.of(new Capability.Link("#entity:Order", "business/billing", "order")));

    assertThat(new FactPage(400).render(capability))
        .contains("## Named in other contexts")
        .contains("[business/billing/order](../../../business/billing/order/facts.md)");
  }

  @Test
  void rowOfExactlyTheNodeBudgetKeepsItsWholeSummary() {
    Fact fact =
        new Fact("#entity:Order", NodeKind.ENTITY, "Order", "shop/Order.code", "An order", "Order");

    String page = new FactPage(58).render(new Capability("order", List.of(fact), List.of()));

    assertThat(page).contains("| `#entity:Order` | Order | `shop/Order.code` | An order |");
  }

  @Test
  void rowWithRoomForNothingButTheCutMarkLosesItsSummary() {
    Fact fact =
        new Fact("#entity:Order", NodeKind.ENTITY, "Order", "shop/Order.code", "An order", "Order");

    String page = new FactPage(53).render(new Capability("order", List.of(fact), List.of()));

    assertThat(page).contains("| `#entity:Order` | Order | `shop/Order.code` |  |");
  }

  @Test
  void rowWithRoomForOneCharacterMoreThanTheCutMarkKeepsItAndTheMark() {
    Fact fact =
        new Fact("#entity:Order", NodeKind.ENTITY, "Order", "shop/Order.code", "An order", "Order");

    String page = new FactPage(54).render(new Capability("order", List.of(fact), List.of()));

    assertThat(page).contains("| `#entity:Order` | Order | `shop/Order.code` | A... |");
  }

  @Test
  void factsNamedInOneHomeAreCountedInThePluralAndOneInTheSingular() {
    Capability capability =
        new Capability(
            "order",
            List.of(),
            List.of(
                new Capability.Link("#entity:A", "business/billing", "order"),
                new Capability.Link("#entity:B", "business/billing", "order"),
                new Capability.Link("#entity:C", "business/cart", "cart")));

    assertThat(new FactPage(400).render(capability))
        .contains("- 2 facts are homed in [business/billing/order]")
        .contains("- 1 fact is homed in [business/cart/cart]");
  }
}
