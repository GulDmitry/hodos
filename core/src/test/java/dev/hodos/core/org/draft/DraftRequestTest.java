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

  @Test
  void promptNamesCopyKeysAndGlossaryWhenTheyAreGiven() {
    DraftRequest request =
        new DraftRequest(
            "orders",
            "facts",
            List.of(),
            List.of("orders.title"),
            List.of(),
            List.of("order: a purchase"),
            500);

    assertThat(request.prompts().getFirst())
        .contains("Copy keys:\n- orders.title", "Glossary:\n- order: a purchase");
  }

  @Test
  void factPageFillingTheCapExactlyIsAskedWholeInOnePrompt() {
    String prefix = "Capability: c\n\nFact page:\n";
    int room = 300 * 4 - DraftRequest.SHAPE.length() - 1;
    String page = "x".repeat(room - prefix.length() - 1) + "\n";
    DraftRequest request =
        new DraftRequest("c", page, List.of(), List.of(), List.of(), List.of(), 300);

    assertThat(request.prompts()).containsExactly(prefix + page + "\n\n" + DraftRequest.SHAPE);
  }

  @Test
  void factPageOneCharacterPastTheCapIsCutToTheCap() {
    String prefix = "Capability: c\n\nFact page:\n";
    int room = 300 * 4 - DraftRequest.SHAPE.length() - 1;
    String page = "x".repeat(room - prefix.length() + 1);
    DraftRequest request =
        new DraftRequest("c", page, List.of(), List.of(), List.of(), List.of(), 300);

    assertThat(request.prompts())
        .containsExactly(prefix + "x".repeat(room - prefix.length()) + "\n\n" + DraftRequest.SHAPE);
  }

  @Test
  void linesFillingPartExactlyStayInIt() {
    String prefix = "Capability: c\n\nFact page:\n";
    int budget = 300 * 4 - DraftRequest.SHAPE.length() - 1 - prefix.length();
    String first = "a".repeat(budget / 2 - 1);
    String second = "b".repeat(budget - first.length() - 1);
    String page = first + "\n" + second + "\n" + "c".repeat(budget);
    DraftRequest request =
        new DraftRequest("c", page, List.of(), List.of(), List.of(), List.of(), 300);

    assertThat(request.prompts())
        .containsExactly(
            prefix + first + "\n" + second + "\n\n" + DraftRequest.SHAPE,
            prefix + "c".repeat(budget) + "\n\n" + DraftRequest.SHAPE);
  }

  @Test
  void lineOneCharacterTooLongForThePartStartsTheNext() {
    String prefix = "Capability: c\n\nFact page:\n";
    int budget = 300 * 4 - DraftRequest.SHAPE.length() - 1 - prefix.length();
    String first = "a".repeat(budget / 2 - 1);
    String second = "b".repeat(budget - first.length());
    String page = first + "\n" + second + "\n" + "c".repeat(budget);
    DraftRequest request =
        new DraftRequest("c", page, List.of(), List.of(), List.of(), List.of(), 300);

    assertThat(request.prompts())
        .containsExactly(
            prefix + first + "\n\n" + DraftRequest.SHAPE,
            prefix + second + "\n\n" + DraftRequest.SHAPE,
            prefix + "c".repeat(budget) + "\n\n" + DraftRequest.SHAPE);
  }

  @Test
  void sourcesFillingTheCapLeaveTheFactPageItsStartOnly() {
    String head = "Capability: c\n\nFact page:\n";
    String tail = "\n\nDescriptions:\n- ";
    int room = 300 * 4 - DraftRequest.SHAPE.length() - 1;
    String description = "d".repeat(room - head.length() - tail.length());
    DraftRequest request =
        new DraftRequest(
            "c", "pagepage", List.of(description), List.of(), List.of(), List.of(), 300);

    assertThat(request.prompts())
        .containsExactly(
            (head + "pagepage" + tail + description).substring(0, room)
                + "\n\n"
                + DraftRequest.SHAPE);
  }
}
