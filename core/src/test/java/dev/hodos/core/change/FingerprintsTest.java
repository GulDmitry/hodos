package dev.hodos.core.change;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.port.SpecTree;
import org.junit.jupiter.api.Test;

class FingerprintsTest {

  @Test
  void aRequirementWrappedAnewKeepsItsFingerprint() {
    SpecTree before =
        new TestRevisionBuilder()
            .page("s.md", "# S\n### Requirement: Pay\nA user SHALL pay\nby card.\n")
            .requirement("s#pay", "s.md", 2, 4)
            .tree();
    SpecTree after =
        new TestRevisionBuilder()
            .page("s.md", "# S\n### Requirement: Pay\nA user SHALL   pay by card.\n")
            .requirement("s#pay", "s.md", 2, 3)
            .tree();

    assertThat(new Fingerprints(after).of(after.graph().nodes().getFirst()))
        .isEqualTo(new Fingerprints(before).of(before.graph().nodes().getFirst()));
  }

  @Test
  void aChangedScenarioChangesItsRequirementsFingerprint() {
    SpecTree before =
        new TestRevisionBuilder()
            .page(
                "s.md",
                "### Requirement: Pay\nA user SHALL pay.\n#### Scenario: Card\n- **THEN** paid\n")
            .requirement("s#pay", "s.md", 1, 4)
            .tree();
    SpecTree after =
        new TestRevisionBuilder()
            .page(
                "s.md",
                """
                ### Requirement: Pay
                A user SHALL pay.
                #### Scenario: Card
                - **THEN** refused
                """)
            .requirement("s#pay", "s.md", 1, 4)
            .tree();

    assertThat(new Fingerprints(after).of(after.graph().nodes().getFirst()))
        .isNotEqualTo(new Fingerprints(before).of(before.graph().nodes().getFirst()));
  }

  @Test
  void aRequirementMovedInItsFileKeepsItsFingerprint() {
    SpecTree before =
        new TestRevisionBuilder()
            .page("s.md", "### Requirement: Pay\nA user SHALL pay.\n")
            .requirement("s#pay", "s.md", 1, 2)
            .tree();
    SpecTree after =
        new TestRevisionBuilder()
            .page("s.md", "# S\n\nIntro.\n\n### Requirement: Pay\nA user SHALL pay.\n")
            .requirement("s#pay", "s.md", 5, 6)
            .tree();

    assertThat(new Fingerprints(after).of(after.graph().nodes().getFirst()))
        .isEqualTo(new Fingerprints(before).of(before.graph().nodes().getFirst()));
  }
}
