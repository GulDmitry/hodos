package dev.hodos.core.org.draft;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.port.FakeSpecFormat;
import org.junit.jupiter.api.Test;

class AcceptanceTest {

  @Test
  void acceptRemovesTheMarkerAndStampsItsLinks() {
    String page =
        """
        # orders draft requirements

        ### Requirement: List
        <!-- hodos:draft -->
        <!-- hodos:cites `op:get-orders` `op:post-orders` -->
        The system SHALL list orders.

        ### Requirement: Other
        <!-- hodos:draft -->
        <!-- hodos:cites `op:get-orders` -->
        The system SHALL do more.
        """;

    String accepted =
        new Acceptance(new FakeSpecFormat("### Requirement:")).accept(page, "list").orElseThrow();

    assertThat(accepted)
        .contains("### Requirement: List\nSpecifies: `op:get-orders` `op:post-orders`\n")
        .contains("### Requirement: Other\n<!-- hodos:draft -->");
    assertThat(accepted.split("hodos:draft", -1)).hasSize(2);
  }

  @Test
  void requirementWithoutTheMarkerIsNotAccepted() {
    String page =
        """
        ### Requirement: List
        <!-- hodos:cites `op:get-orders` -->
        The system SHALL list orders.
        """;

    assertThat(new Acceptance(new FakeSpecFormat("### Requirement:")).accept(page, "List"))
        .isEmpty();
  }

  @Test
  void acceptedFieldIsNamedByTheWordItsLayerGives() {
    String page =
        """
        ### Requirement: Number
        <!-- hodos:draft -->
        <!-- hodos:cites `#field:schema:invoice.number` -->
        The system SHALL number invoices.
        """;

    assertThat(
            new Acceptance(new FakeSpecFormat("### Requirement:"))
                .accept(page, "number")
                .orElseThrow())
        .contains("Specifies: `invoice.number`\n");
  }

  @Test
  void requirementTheNameDoesNotMatchIsNotAccepted() {
    String page =
        """
        ### Requirement: List
        <!-- hodos:draft -->
        <!-- hodos:cites `op:get-orders` -->
        """;

    assertThat(new Acceptance(new FakeSpecFormat("### Requirement:")).accept(page, "Missing"))
        .isEmpty();
  }

  @Test
  void requirementAtTheEndOfThePageWithoutTheMarkerIsNotAccepted() {
    assertThat(
            new Acceptance(new FakeSpecFormat("### Requirement:"))
                .accept("### Requirement: List", "List"))
        .isEmpty();
  }
}
