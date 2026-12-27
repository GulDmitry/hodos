package dev.hodos.advise;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.advise.Recommender;
import java.util.List;
import org.junit.jupiter.api.Test;

class RecommendersTest {

  @Test
  void everyKindOfAdviceHasItsRecommender() {
    assertThat(Recommenders.all(_ -> false, List.of())).hasSize(12);
  }

  @Test
  void whenTheDefaultRecommendersAreListedThenTheUnmeasuredSplitOfSubjectsIsNotAmongThem() {
    assertThat(Recommenders.all(_ -> false, List.of()))
        .extracting(Recommender::getClass)
        .doesNotContain(SplitSubjectsRecommender.class);
  }
}
