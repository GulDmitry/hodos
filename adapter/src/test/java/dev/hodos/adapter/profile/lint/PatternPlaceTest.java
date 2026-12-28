package dev.hodos.adapter.profile.lint;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.InstanceOfAssertFactories.STRING;

import java.util.List;
import org.junit.jupiter.api.Test;

class PatternPlaceTest {

  @Test
  void mentionPatternMatchingEmptyTextFailsLoadingNamingIt() {
    assertThat(PatternPlace.MENTION.problems("(?P<id>R\\d+)?", "/mentions/0/pattern", List.of()))
        .singleElement(STRING)
        .contains("`(?P<id>R\\d+)?`", "/mentions/0/pattern", "empty text");
  }
}
