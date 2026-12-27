package dev.hodos.core.org.draft;

import dev.hodos.core.port.FakeSpecFormat;
import java.util.List;

final class TestDraftBuilder {

  private final StringBuilder answer = new StringBuilder();

  TestDraftBuilder requirement(String name, String sentence, String cites) {
    answer
        .append("### Requirement: ")
        .append(name)
        .append("\n")
        .append(sentence)
        .append("\nCites: ")
        .append(cites)
        .append(
            "\n\n#### Scenario: listed\n- **WHEN** a client asks\n- **THEN** the orders return\n");
    return this;
  }

  String build() {
    return answer.toString();
  }

  DraftRequest request() {
    return new DraftRequest(
        "orders",
        "| `op:get-orders` |",
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        500,
        new FakeSpecFormat("### Requirement:"));
  }
}
