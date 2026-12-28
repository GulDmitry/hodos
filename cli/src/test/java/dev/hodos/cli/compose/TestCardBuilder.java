package dev.hodos.cli.compose;

import dev.hodos.core.appindex.Card;
import java.util.List;
import java.util.stream.Stream;

final class TestCardBuilder {

  private final String id;
  private int preconditions;

  TestCardBuilder(String id) {
    this.id = id;
  }

  TestCardBuilder preconditions(int count) {
    preconditions = count;
    return this;
  }

  Card build() {
    return new Card(
        id,
        "A",
        Stream.generate(() -> "the cart holds an item").limit(preconditions).toList(),
        List.of(),
        List.of());
  }
}
