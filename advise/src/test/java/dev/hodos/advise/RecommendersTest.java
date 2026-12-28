package dev.hodos.advise;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class RecommendersTest {

  @Test
  void everyKindOfAdviceHasItsRecommender() {
    assertThat(Recommenders.all(_ -> false, List.of())).hasSize(12);
  }
}
