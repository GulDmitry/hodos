package dev.hodos.core.port;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Span;
import java.util.List;
import org.junit.jupiter.api.Test;

class SourceQueriesTest {

  @Test
  void matchGivesItsFirstCaptureOfNameAndEveryCaptureOfThatNameInOrder() {
    SourceQueries.Match match =
        new SourceQueries.Match(
            List.of(
                new SourceQueries.Capture("id", "a", new Span("A.java", 1, 1)),
                new SourceQueries.Capture("other", "x", new Span("A.java", 1, 1)),
                new SourceQueries.Capture("id", "b", new Span("A.java", 1, 1))));

    assertThat(match.first("id")).map(SourceQueries.Capture::text).hasValue("a");
    assertThat(match.all("id")).extracting(SourceQueries.Capture::text).containsExactly("a", "b");
    assertThat(match.first("none")).isEmpty();
    assertThat(match.all("none")).isEmpty();
  }
}
