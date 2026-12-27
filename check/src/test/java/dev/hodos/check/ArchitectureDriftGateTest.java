package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.model.Finding;
import org.junit.jupiter.api.Test;

class ArchitectureDriftGateTest {

  @Test
  void callBetweenContainersWithNoRelationshipIsAnAdvisoryFinding() {
    FakeSpecTree tree = new TestOrgGraphBuilder().webCallingApi().tree(NodeKind.CONTAINER);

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
        new TestOrgGraphBuilder()
            .container("shop-api", "Api", "Checkout")
            .container("shop-web", "Web", "Checkout")
            .relationship("Shop/Web", "Shop/Api")
            .tree(NodeKind.CONTAINER);

    assertThat(new ArchitectureDriftGate(false).run(tree).findings())
        .extracting(Finding::advisory, Finding::line)
        .containsExactly(org.assertj.core.groups.Tuple.tuple(true, 30));
  }

  @Test
  void relationshipToAnExternalSystemIsNotJudged() {
    FakeSpecTree tree =
        new TestOrgGraphBuilder()
            .container("shop-web", "Web", "Checkout")
            .unowned("Pay", "Element,Container,External")
            .relationship("Shop/Web", "Shop/Pay")
            .tree(NodeKind.CONTAINER);

    assertThat(new ArchitectureDriftGate(false).run(tree).findings()).isEmpty();
  }

  @Test
  void relationshipFromOneContainerNoMountHoldsIsNotJudged() {
    FakeSpecTree tree =
        new TestOrgGraphBuilder()
            .container("shop-web", "Web", "Checkout")
            .unowned("Legacy", "Element,Container")
            .relationship("Shop/Legacy", "Shop/Web")
            .tree(NodeKind.CONTAINER);

    assertThat(new ArchitectureDriftGate(false).run(tree).findings()).isEmpty();
  }

  @Test
  void relationshipToOneContainerNoMountHoldsIsNotJudged() {
    FakeSpecTree tree =
        new TestOrgGraphBuilder()
            .container("shop-web", "Web", "Checkout")
            .unowned("Legacy", "Element,Container")
            .relationship("Shop/Web", "Shop/Legacy")
            .tree(NodeKind.CONTAINER);

    assertThat(new ArchitectureDriftGate(false).run(tree).findings()).isEmpty();
  }

  @Test
  void relationshipTheCallsSupportIsNotReportedWhicheverWayItPoints() {
    FakeSpecTree tree =
        new TestOrgGraphBuilder()
            .webCallingApi()
            .relationship("Shop/Api", "Shop/Web")
            .tree(NodeKind.CONTAINER);

    assertThat(new ArchitectureDriftGate(false).run(tree).findings()).isEmpty();
  }

  @Test
  void setGatingItExitsOne() {
    assertThat(
            new ArchitectureDriftGate(true)
                .run(new TestOrgGraphBuilder().webCallingApi().tree(NodeKind.CONTAINER))
                .findings())
        .extracting(Finding::advisory)
        .containsExactly(false);
  }
}
