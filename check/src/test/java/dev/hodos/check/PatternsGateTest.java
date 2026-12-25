package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.model.Finding;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PatternsGateTest {

  private static final String FILE = "spec.md";

  @ParameterizedTest
  @ValueSource(
      strings = {
        "When an order is placed, the system SHALL send a mail.",
        "While the cart is open, the system SHALL keep its prices.",
        "If the payment fails, then the system SHALL cancel the order.",
        "Where invoices are enabled, the system SHALL create one.",
        "The system SHALL keep the order."
      })
  void shallSentenceOpeningWhenOrWhileOrIfOrWhereOrAnySubjectMatchesItsPattern(String sentence) {
    assertThat(gate(sentence).findings()).isEmpty();
  }

  @Test
  void sentenceWithNoShallIsAnAdvisoryFinding() {
    assertThat(gate("The system keeps the order.").findings())
        .containsExactly(
            new Finding(
                "patterns",
                FILE,
                2,
                "the sentence has no `shall`, so it matches no EARS pattern: `The system keeps the"
                    + " order.`",
                true));
  }

  @Test
  void keywordSentenceWithNoCommaMatchesNoPattern() {
    assertThat(gate("When an order is placed the system SHALL send a mail.").findings())
        .extracting(Finding::advisory)
        .containsExactly(true);
  }

  private static dev.hodos.core.gate.GateResult gate(String sentence) {
    String text =
        "### Requirement: Place\n"
            + sentence
            + "\n\n#### Scenario: Placed\n- **WHEN** a\n- **THEN** b\n";
    return new PatternsGate(false)
        .run(
            new FakeSpecTree(
                new TestOrgGraphBuilder().requirement(FILE, 1, 6).scenario(FILE, 4, 6).build(),
                Set.of(),
                Set.of(NodeKind.REQUIREMENT),
                Map.of(),
                Map.of(FILE, text)));
  }
}
