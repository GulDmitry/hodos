package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.model.Finding;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ArchitectureDriftGateTest {

  @Test
  void callBetweenContainersWithNoRelationshipIsAnAdvisoryFinding() {
    FakeSpecTree tree = tree(calling());

    assertThat(new ArchitectureDriftGate(false).run(tree).findings())
        .extracting(Finding::advisory, Finding::message)
        .containsExactly(
            org.assertj.core.groups.Tuple.tuple(
                true,
                "`Shop/Web` calls `Shop/Api` (`GET /orders`), and the model"
                    + " holds no relationship between them"));
  }

  @Test
  void relationshipNoCodeSupportsIsAnAdvisoryFinding() {
    FakeSpecTree tree =
        tree(
            new TestOrgGraphBuilder()
                .container("shop-api", "Api", "Checkout")
                .container("shop-web", "Web", "Checkout")
                .relationship("Shop/Web", "Shop/Api"));

    assertThat(new ArchitectureDriftGate(false).run(tree).findings())
        .extracting(Finding::advisory, Finding::line)
        .containsExactly(org.assertj.core.groups.Tuple.tuple(true, 30));
  }

  @Test
  void relationshipToAnExternalSystemIsNotJudged() {
    FakeSpecTree tree =
        tree(
            new TestOrgGraphBuilder()
                .container("shop-web", "Web", "Checkout")
                .unowned("Pay", "Element,Container,External")
                .relationship("Shop/Web", "Shop/Pay"));

    assertThat(new ArchitectureDriftGate(false).run(tree).findings()).isEmpty();
  }

  @Test
  void relationshipFromAContainerNoMountHoldsIsNotJudged() {
    FakeSpecTree tree =
        tree(
            new TestOrgGraphBuilder()
                .container("shop-web", "Web", "Checkout")
                .unowned("Legacy", "Element,Container")
                .relationship("Shop/Legacy", "Shop/Web"));

    assertThat(new ArchitectureDriftGate(false).run(tree).findings()).isEmpty();
  }

  @Test
  void relationshipTheCallsSupportIsNotReportedWhicheverWayItPoints() {
    FakeSpecTree tree = tree(calling().relationship("Shop/Api", "Shop/Web"));

    assertThat(new ArchitectureDriftGate(false).run(tree).findings()).isEmpty();
  }

  @Test
  void setGatingItExitsOne() {
    assertThat(new ArchitectureDriftGate(true).run(tree(calling())).findings())
        .extracting(Finding::advisory)
        .containsExactly(false);
  }

  private static TestOrgGraphBuilder calling() {
    return new TestOrgGraphBuilder()
        .container("shop-api", "Api", "Checkout")
        .container("shop-web", "Web", "Checkout")
        .serving("shop-api", "GET /orders")
        .requesting("shop-web", "cart", "GET /orders");
  }

  private static FakeSpecTree tree(TestOrgGraphBuilder graph) {
    return new FakeSpecTree(
        graph.build(), Set.of(), Set.of(NodeKind.CONTAINER), Map.of(), Map.of());
  }
}
