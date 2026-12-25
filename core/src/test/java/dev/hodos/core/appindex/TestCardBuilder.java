package dev.hodos.core.appindex;

import java.util.List;
import java.util.Optional;

final class TestCardBuilder {

  private String title = "X";
  private String target = "POST /x";

  TestCardBuilder title(String value) {
    title = value;
    return this;
  }

  TestCardBuilder target(String value) {
    target = value;
    return this;
  }

  Card build() {
    return new Card(
        "shop#requirement:x",
        title,
        List.of(),
        List.of(
            new Step(
                Binding.OPERATION,
                "#operation:" + target,
                target,
                Optional.empty(),
                Optional.empty(),
                Effect.WRITE,
                "",
                "")),
        List.of());
  }
}
