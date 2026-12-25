package dev.hodos.core.org.draft;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class DraftRequestTest {

  @Test
  void promptPastTheTokenCapIsCutButKeepsTheShapeAndTheCapability() {
    DraftRequest request =
        new DraftRequest(
            "orders", "x".repeat(10_000), List.of(), List.of(), List.of(), List.of(), 300);

    assertThat(request.prompt().length()).isLessThanOrEqualTo(300 * 4 + 40);
    assertThat(request.prompt()).startsWith("Capability: orders").contains("### Requirement:");
  }

  @Test
  void promptNamesEachGivenSourceAndSkipsAnEmptyOne() {
    DraftRequest request =
        new DraftRequest(
            "orders",
            "facts",
            List.of("lists orders"),
            List.of(),
            List.of("listsOrders"),
            List.of(),
            500);

    assertThat(request.prompt())
        .contains("Descriptions:\n- lists orders", "Test names:\n- listsOrders");
    assertThat(request.prompt()).doesNotContain("Copy keys", "Glossary");
  }
}
