package dev.hodos.core.port;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.Span;
import java.util.List;
import org.junit.jupiter.api.Test;

class SourceQueriesTest {

  private static final Span SPAN = new Span("A.java", 1, 1);

  @Test
  void matchGivesItsFirstCaptureOfNameAndEveryCaptureOfThatNameInOrder() {
    SourceQueries.Match match =
        new SourceQueries.Match(
            List.of(
                new SourceQueries.Capture("id", "a", SPAN),
                new SourceQueries.Capture("other", "x", SPAN),
                new SourceQueries.Capture("id", "b", SPAN)));

    assertThat(match.first("id")).map(SourceQueries.Capture::text).hasValue("a");
    assertThat(match.all("id")).extracting(SourceQueries.Capture::text).containsExactly("a", "b");
    assertThat(match.first("none")).isEmpty();
    assertThat(match.all("none")).isEmpty();
  }
}
