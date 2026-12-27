package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.finding.Finding;
import dev.hodos.core.graph.NodeKind;
import org.junit.jupiter.api.Test;

class EvidenceGateTest {

  @Test
  void acceptedRequirementCitingOneRemovedFactIsReported() {
    String file = "organization/business/checkout/order/spec.md";
    String text =
        """
        ### Requirement: Place
        The system SHALL place an order.
        <!-- hodos:cites `#operation:Place` `#operation:Gone` -->
        """;

    assertThat(
            new EvidenceGate()
                .run(
                    new TestOrgGraphBuilder()
                        .container("shop-api", "Api", "Checkout")
                        .operation("shop-api", "Place")
                        .requirement(file, 1, text.split("\n").length)
                        .text(file, text)
                        .tree(NodeKind.REQUIREMENT))
                .findings())
        .containsExactly(
            new Finding(
                "evidence",
                file,
                1,
                "the requirement cites `#operation:Gone`, which no layer of this tree holds"));
  }

  @Test
  void unacceptedDraftIsReported() {
    String file = "organization/business/checkout/order/spec.md";
    String text =
        """
        ### Requirement: Place
        <!-- hodos:draft -->
        The system SHALL place an order.
        <!-- hodos:cites `#operation:Place` -->
        """;

    assertThat(
            new EvidenceGate()
                .run(
                    new TestOrgGraphBuilder()
                        .container("shop-api", "Api", "Checkout")
                        .operation("shop-api", "Place")
                        .requirement(file, 1, text.split("\n").length)
                        .text(file, text)
                        .tree(NodeKind.REQUIREMENT))
                .findings())
        .extracting(Finding::line, Finding::message)
        .containsExactly(
            org.assertj.core.groups.Tuple.tuple(
                2,
                "the requirement is an unaccepted draft; accept it with `hodos org accept` or"
                    + " delete it"));
  }

  @Test
  void draftCitingNoFactIsReported() {
    String file = "organization/business/checkout/order/spec.md";
    String text = "### Requirement: Place\n<!-- hodos:draft -->\nThe system SHALL place.\n";

    assertThat(
            new EvidenceGate()
                .run(
                    new TestOrgGraphBuilder()
                        .container("shop-api", "Api", "Checkout")
                        .operation("shop-api", "Place")
                        .requirement(file, 1, text.split("\n").length)
                        .text(file, text)
                        .tree(NodeKind.REQUIREMENT))
                .findings())
        .extracting(Finding::message)
        .contains("the drafted requirement cites no fact");
  }

  @Test
  void writtenRequirementWithNoMarkerIsLeftAlone() {
    String file = "organization/business/checkout/order/spec.md";
    String text = "### Requirement: Place\nThe system SHALL place an order.\n";

    assertThat(
            new EvidenceGate()
                .run(
                    new TestOrgGraphBuilder()
                        .container("shop-api", "Api", "Checkout")
                        .operation("shop-api", "Place")
                        .requirement(file, 1, text.split("\n").length)
                        .text(file, text)
                        .tree(NodeKind.REQUIREMENT))
                .findings())
        .isEmpty();
  }
}
