package dev.hodos.core.org.draft;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class DraftRequestTest {

  @Test
  void aLineLongerThanThePromptIsCutButKeepsTheShapeAndTheCapability() {
    DraftRequest request =
        new DraftRequest(
            "orders", "x".repeat(10_000), List.of(), List.of(), List.of(), List.of(), 300);

    assertThat(request.prompts())
        .singleElement()
        .satisfies(prompt -> {
          assertThat(prompt.length()).isLessThanOrEqualTo(300 * 4 + 40);
          assertThat(prompt).startsWith("Capability: orders").contains("### Requirement:");
        });
  }

  @Test
  void factPagePastTheTokenCapIsReadInPartsOfWholeLines() {
    String filler = " " + "x".repeat(400);
    String page =
        "- `op:a`" + filler + "\n- `op:b`" + filler + "\n- `op:c`" + filler + "\n- `op:d`" + filler;
    DraftRequest request =
        new DraftRequest("orders", page, List.of(), List.of(), List.of(), List.of(), 300);

    List<String> prompts = request.prompts();

    assertThat(prompts).hasSize(2);
    assertThat(prompts.getFirst()).contains("`op:a`", "`op:b`").doesNotContain("`op:c`", "`op:d`");
    assertThat(prompts.getLast()).contains("`op:c`", "`op:d`").doesNotContain("`op:a`", "`op:b`");
    assertThat(prompts)
        .allSatisfy(prompt -> {
          assertThat(prompt).startsWith("Capability: orders").contains("### Requirement:");
          assertThat(prompt.length()).isLessThanOrEqualTo(300 * 4 + 40);
        });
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

    assertThat(request.prompts().getFirst())
        .contains("Descriptions:\n- lists orders", "Test names:\n- listsOrders");
    assertThat(request.prompts().getFirst()).doesNotContain("Copy keys", "Glossary");
  }
}
