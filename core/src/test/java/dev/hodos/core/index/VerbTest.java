package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.util.List;
import org.junit.jupiter.api.Test;

class VerbTest {

  @Test
  void verbsAreIndexRouteSearchOpenNeighboursInThatOrderEachWithItsParametersAndDescription() {
    assertThat(Verb.values())
        .extracting(Verb::label, Verb::parameters, verb -> verb.description().isEmpty())
        .containsExactly(
            tuple("index", List.of(), false),
            tuple("route", List.of("task"), false),
            tuple("search", List.of("query", "kind"), false),
            tuple("open", List.of("id"), false),
            tuple("neighbours", List.of("id", "edge"), false));
  }
}
