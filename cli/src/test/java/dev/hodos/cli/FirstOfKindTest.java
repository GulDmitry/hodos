package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.advise.Evidence;
import dev.hodos.core.advise.Recommendation;
import java.util.List;
import org.junit.jupiter.api.Test;

class FirstOfKindTest {

  private final Recommendation split =
      new Recommendation("split-node", List.of("a.md"), "", List.of(), new Evidence(false, ""));
  private final Recommendation flatten =
      new Recommendation(
          "flatten-index", List.of("index.md"), "", List.of(), new Evidence(false, ""));

  @Test
  void askingForOneKindSkipsTheRecommendationsOfOtherKindsListedBeforeIt() {
    assertThat(new FirstOfKind("flatten-index").of(List.of(split, flatten))).contains(flatten);
  }

  @Test
  void askingForKindTheListLacksGivesNothing() {
    assertThat(new FirstOfKind("typed-field").of(List.of(split, flatten))).isEmpty();
  }
}
