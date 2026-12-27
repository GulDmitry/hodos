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
                    "shop/Place.java",
                    "",
                    "Order"),
                new Fact(
                    "#entity:Order",
                    NodeKind.ENTITY,
                    "Order",
                    "shop/Order.java",
                    "An order",
                    "Order"),
                new Fact(
                    "#operation:Cancel",
                    NodeKind.OPERATION,
                    "Cancel",
                    "shop/Cancel.java",
                    "",
                    "Order")),
            List.of());

    String page = new FactPage(400).render(capability);

    assertThat(page)
        .startsWith("# order facts\n\n3 facts read from code and contracts")
        .contains("## Entity", "## Operation")
        .containsSubsequence("`#operation:Cancel`", "`#operation:Place`")
        .contains("| `#entity:Order` | Order | `shop/Order.java` | An order |");
  }

  @Test
  void rowPastTheNodeBudgetIsCutWithItsIdKept() {
    Fact fact =
        new Fact(
            "#entity:Order",
            NodeKind.ENTITY,
            "Order",
            "shop/Order.java",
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
        new Fact("#entity:Order", NodeKind.ENTITY, "Order", "shop/Order.java", "An order", "Order");

    String page = new FactPage(10).render(new Capability("order", List.of(fact), List.of()));

    assertThat(page).contains("| `#entity:Order` | Order | `shop/Order.java` |  |");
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
}
