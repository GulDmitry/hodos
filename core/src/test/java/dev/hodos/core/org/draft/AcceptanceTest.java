package dev.hodos.core.org.draft;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class AcceptanceTest {

  private static final String PAGE =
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

  @Test
  void acceptRemovesTheMarkerAndStampsItsLinks() {
    String accepted = Acceptance.accept(PAGE, "list").orElseThrow();

    assertThat(accepted)
        .contains("### Requirement: List\nSpecifies: `op:get-orders` `op:post-orders`\n")
        .contains("### Requirement: Other\n<!-- hodos:draft -->");
    assertThat(accepted.split("hodos:draft", -1)).hasSize(2);
  }

  @Test
  void requirementWithoutTheMarkerIsNotAccepted() {
    assertThat(Acceptance.accept(PAGE.replace("<!-- hodos:draft -->\n", ""), "List")).isEmpty();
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

    assertThat(Acceptance.accept(page, "number").orElseThrow())
        .contains("Specifies: `invoice.number`\n");
  }
}
