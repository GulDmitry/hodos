package dev.hodos.proof;

import java.util.stream.Collectors;
import java.util.stream.Stream;

final class TestSpecBuilder {

  String holdingScenarios() {
    return Stream.of(
            "### Requirement: Hold",
            "#### Scenario: Holding",
            "- **THEN** the cart holds it",
            "#### Scenario: Other",
            "- **THEN** more")
        .collect(Collectors.joining("\n", "", "\n"));
  }
}
