package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.model.Finding;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class LayerSeparationGateTest {

  private static final String TEXT =
      "### Requirement: Dispatch\nThe system SHALL send the order from node-1 to the user.\n";

  @Test
  void businessRequirementNamingADeploymentNodeIsAnAdvisoryFinding() {
    FakeSpecTree tree = tree("organization/business/checkout/order/spec.md");

    assertThat(new LayerSeparationGate(false).run(tree).findings())
        .containsExactly(
            new Finding(
                "layers",
                "organization/business/checkout/order/spec.md",
                2,
                "a business requirement names the host `node-1`; the infrastructure store of its"
                    + " system holds it",
                true));
  }

  @Test
  void infrastructureRequirementNamingOneIsNotReported() {
    FakeSpecTree tree = tree("organization/infrastructure/shop/containers/spec.md");

    assertThat(new LayerSeparationGate(false).run(tree).findings()).isEmpty();
  }

  @Test
  void setGatingTheFindingIsNotAdvisory() {
    assertThat(
            new LayerSeparationGate(true)
                .run(tree("organization/business/checkout/order/spec.md"))
                .findings())
        .extracting(Finding::advisory)
        .containsExactly(false);
  }

  private static FakeSpecTree tree(String file) {
    return new FakeSpecTree(
        new TestOrgGraphBuilder()
            .container("shop-api", "Api", "Checkout")
            .instance("Live/node-1/Api", "Shop/Api")
            .requirement(file, 1, 2)
            .build(),
        Set.of(),
        Set.of(NodeKind.REQUIREMENT),
        Map.of(),
        Map.of(file, TEXT));
  }
}
