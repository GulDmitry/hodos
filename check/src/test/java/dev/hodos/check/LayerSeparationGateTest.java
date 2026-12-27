package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.gate.GateResult;
import dev.hodos.core.graph.NodeKind;
import java.util.Map;
import org.junit.jupiter.api.Test;

class LayerSeparationGateTest {

  @Test
  void businessRequirementNamingOneDeploymentNodeIsReported() {
    FakeSpecTree tree =
        new TestOrgGraphBuilder()
            .container("shop-api", "Api", "Checkout")
            .instance("Live/node-1/Api", "Shop/Api")
            .specs()
            .requirement("organization/business/checkout/order/spec.md", 1, 2)
            .text(
                "organization/business/checkout/order/spec.md",
                "### Requirement: Dispatch\nThe system SHALL send the order from node-1 to the"
                    + " user.\n")
            .tree(NodeKind.REQUIREMENT);

    assertThat(new LayerSeparationGate().run(tree).findings())
        .containsExactly(
            new Finding(
                "layers",
                "organization/business/checkout/order/spec.md",
                2,
                "a business requirement names the host `node-1`; the infrastructure store of its"
                    + " system holds it"));
  }

  @Test
  void infrastructureRequirementNamingOneIsNotReported() {
    FakeSpecTree tree =
        new TestOrgGraphBuilder()
            .container("shop-api", "Api", "Checkout")
            .instance("Live/node-1/Api", "Shop/Api")
            .specs()
            .requirement("organization/infrastructure/shop/containers/spec.md", 1, 2)
            .text(
                "organization/infrastructure/shop/containers/spec.md",
                "### Requirement: Dispatch\nThe system SHALL send the order from node-1 to the"
                    + " user.\n")
            .tree(NodeKind.REQUIREMENT);

    assertThat(new LayerSeparationGate().run(tree).findings()).isEmpty();
  }

  @Test
  void treeWithNoDeploymentModelGivesOneNoticeAndNoFinding() {
    FakeSpecTree tree =
        new TestOrgGraphBuilder()
            .container("shop-api", "Api", "Checkout")
            .specs()
            .requirement("organization/business/checkout/order/spec.md", 1, 2)
            .text(
                "organization/business/checkout/order/spec.md",
                "### Requirement: Dispatch\nThe system SHALL send the order from node-1 to the"
                    + " user.\n")
            .tree(NodeKind.REQUIREMENT);

    GateResult result = new LayerSeparationGate().run(tree);

    assertThat(result.findings()).isEmpty();
    assertThat(result.notices())
        .containsExactly("the tree holds no deployment model, so no requirement was judged");
  }

  @Test
  void businessRequirementNamingOneQueueTheCodeNamesIsOneFinding() {
    FakeSpecTree tree =
        new TestOrgGraphBuilder()
            .container("shop-api", "Api", "Checkout")
            .fact(NodeKind.MESSAGE, "shop-api", "sender", Map.of("publishes", "orders-out"))
            .specs()
            .requirement("organization/business/checkout/order/spec.md", 1, 2)
            .text(
                "organization/business/checkout/order/spec.md",
                "### Requirement: Dispatch\nThe system SHALL publish each order to orders-out.\n")
            .tree(NodeKind.REQUIREMENT);

    assertThat(new LayerSeparationGate().run(tree).findings())
        .extracting(Finding::message)
        .containsExactly(
            "a business requirement names the queue `orders-out`; the infrastructure store of its"
                + " system holds it");
  }

  @Test
  void whenTheGateReadsAcrossPagesThenItsReasonNamesWhatItReads() {
    assertThat(new LayerSeparationGate().reason()).contains("every other page");
  }
}
