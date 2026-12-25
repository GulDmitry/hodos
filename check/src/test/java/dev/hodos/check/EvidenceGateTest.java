package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.model.Finding;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class EvidenceGateTest {

  private static final String FILE = "organization/business/checkout/order/spec.md";

  @Test
  void acceptedRequirementCitingARemovedFactIsReported() {
    String text =
        """
        ### Requirement: Place
        The system SHALL place an order.
        <!-- hodos:cites `#operation:Place` `#operation:Gone` -->
        """;

    assertThat(gate(text).findings())
        .containsExactly(
            new Finding(
                "evidence",
                FILE,
                1,
                "the requirement cites `#operation:Gone`, which no layer of this tree holds"));
  }

  @Test
  void unacceptedDraftIsReported() {
    String text =
        """
        ### Requirement: Place
        <!-- hodos:draft -->
        The system SHALL place an order.
        <!-- hodos:cites `#operation:Place` -->
        """;

    assertThat(gate(text).findings())
        .extracting(Finding::line, Finding::message)
        .containsExactly(
            org.assertj.core.groups.Tuple.tuple(
                2,
                "the requirement is an unaccepted draft; accept it with `hodos org accept` or"
                    + " delete it"));
  }

  @Test
  void draftCitingNoFactIsReported() {
    String text = "### Requirement: Place\n<!-- hodos:draft -->\nThe system SHALL place.\n";

    assertThat(gate(text).findings())
        .extracting(Finding::message)
        .contains("the drafted requirement cites no fact");
  }

  @Test
  void writtenRequirementWithNoMarkerIsLeftAlone() {
    assertThat(gate("### Requirement: Place\nThe system SHALL place an order.\n").findings())
        .isEmpty();
  }

  private static dev.hodos.core.gate.GateResult gate(String text) {
    return new EvidenceGate()
        .run(
            new FakeSpecTree(
                new TestOrgGraphBuilder()
                    .container("shop-api", "Api", "Checkout")
                    .operation("shop-api", "Place")
                    .requirement(FILE, 1, text.split("\n").length)
                    .build(),
                Set.of(),
                Set.of(NodeKind.REQUIREMENT),
                Map.of(),
                Map.of(FILE, text)));
  }
}
