package dev.hodos.core.appindex;

import java.util.Optional;

final class TestStepBuilder {

  private final String then;

  TestStepBuilder(String then) {
    this.then = then;
  }

  Step build() {
    return new Step(
        Binding.OPERATION,
        "#operation:POST /x",
        "POST /x",
        Optional.empty(),
        Optional.empty(),
        Effect.WRITE,
        "",
        then);
  }
}
