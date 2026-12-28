package dev.hodos.core.org.draft;

import dev.hodos.core.port.FakeSpecFormat;
import java.util.ArrayList;
import java.util.List;

final class TestDraftBuilder {

  private final List<String> blocks = new ArrayList<>();

  TestDraftBuilder requirement(String name, String sentence, String cites) {
    blocks.add(
        """
        ### Requirement: %s
        %s
        Cites: %s

        #### Scenario: listed
        - **WHEN** a client asks
        - **THEN** the orders return
        """
            .formatted(name, sentence, cites));
    return this;
  }

  String build() {
    return String.join("", blocks);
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
