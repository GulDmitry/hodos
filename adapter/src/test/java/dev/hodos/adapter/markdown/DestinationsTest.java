package dev.hodos.adapter.markdown;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.CanonicalId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class DestinationsTest {

  private final Destinations destinations = new Destinations("specs/check/spec.md");

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "../README.md | specs/README.md",
        "/specs/README.md | specs/README.md",
        "#purpose | specs/check/spec.md#purpose",
        "../README.md# | specs/README.md",
        "../README.md#the-index | specs/README.md#the-index",
        "read%20me.md | specs/check/read me.md",
        "../../../README.md | ../README.md",
        "../../src/Main.java#L10 | src/Main.java#L10",
        "scenarios/ | specs/check/scenarios/"
      })
  void aDestinationResolvesFromItsDocumentFromTheRootOrOutOfTheTree(String written, String to) {
    assertThat(destinations.resolve(written).map(Destinations::id)).contains(new CanonicalId(to));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {"https://example.com/missing.md", "mailto:someone@example.com", "//example.com/a"})
  void aDestinationWithSchemeOrHostIsOutside(String destination) {
    assertThat(destinations.resolve(destination).map(Destinations::isOutside)).contains(true);
  }

  @Test
  void aDestinationInsideTheTreeIsNotOutside() {
    assertThat(destinations.resolve("../README.md").map(Destinations::isOutside)).contains(false);
  }

  @Test
  void aDestinationWithBareSpaceDoesNotResolve() {
    assertThat(destinations.resolve("read me.md")).isEmpty();
  }
}
