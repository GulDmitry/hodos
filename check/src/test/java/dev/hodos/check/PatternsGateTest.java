package dev.hodos.check;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.model.Finding;
import dev.hodos.core.port.ForwardingSpecTree;
import dev.hodos.core.port.SpecTree;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PatternsGateTest {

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
    assertThat(
            new PatternsGate(false)
                .run(
                    new TestOrgGraphBuilder()
                        .requirement("spec.md", 1, 6)
                        .scenario("spec.md", 4, 6)
                        .text(
                            "spec.md",
                            "### Requirement: Place\n"
                                + sentence
                                + "\n\n#### Scenario: Placed\n- **WHEN** a\n- **THEN** b\n")
                        .tree(NodeKind.REQUIREMENT))
                .findings())
        .isEmpty();
  }

  @Test
  void sentenceWithNoShallIsAnAdvisoryFinding() {
    assertThat(
            new PatternsGate(false)
                .run(
                    new TestOrgGraphBuilder()
                        .requirement("spec.md", 1, 6)
                        .scenario("spec.md", 4, 6)
                        .text(
                            "spec.md",
                            "### Requirement: Place\n"
                                + "The system keeps the order."
                                + "\n\n#### Scenario: Placed\n- **WHEN** a\n- **THEN** b\n")
                        .tree(NodeKind.REQUIREMENT))
                .findings())
        .containsExactly(
            new Finding(
                "patterns",
                "spec.md",
                2,
                "the sentence has no `shall`, so it matches no EARS pattern: `The system keeps the"
                    + " order.`",
                true));
  }

  @Test
  void keywordSentenceWithNoCommaMatchesNoPattern() {
    assertThat(
            new PatternsGate(false)
                .run(
                    new TestOrgGraphBuilder()
                        .requirement("spec.md", 1, 6)
                        .scenario("spec.md", 4, 6)
                        .text(
                            "spec.md",
                            "### Requirement: Place\n"
                                + "When an order is placed the system SHALL send a mail."
                                + "\n\n#### Scenario: Placed\n- **WHEN** a\n- **THEN** b\n")
                        .tree(NodeKind.REQUIREMENT))
                .findings())
        .extracting(Finding::advisory)
        .containsExactly(true);
  }

  @Test
  void whenPageHoldsManyRequirementsThenItsTextIsReadOnce() {
    String page =
        """
        ### Requirement: A
        The system SHALL a.

        ### Requirement: B
        The system SHALL b.

        ### Requirement: C
        The system SHALL c.
        """;
    SpecTree held =
        new TestOrgGraphBuilder()
            .requirement("spec.md", 1, 3)
            .requirement("spec.md", 4, 6)
            .requirement("spec.md", 7, 9)
            .text("spec.md", page)
            .tree(NodeKind.REQUIREMENT);
    AtomicInteger reads = new AtomicInteger();
    AtomicInteger graphs = new AtomicInteger();
    SpecTree counting =
        new ForwardingSpecTree(held) {
          @Override
          public Optional<String> text(String path) {
            reads.incrementAndGet();
            return super.text(path);
          }

          @Override
          public Graph graph() {
            graphs.incrementAndGet();
            return super.graph();
          }
        };

    new PatternsGate(false).run(counting);

    assertThat(reads).hasValue(1);
    assertThat(graphs).hasValue(1);
  }
}
