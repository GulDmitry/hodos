package dev.hodos.advise;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class RecommendersTest {

  @Test
  void everyKindOfAdviceHasItsRecommender() {
    assertThat(Recommenders.all(_ -> false, Optional.empty())).hasSize(9);
  }
}
