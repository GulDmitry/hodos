package dev.hodos.core.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class GatingTest {

  @Test
  void gateIsSetGatingOnlyWhenTheListNamesIt() {
    Gating gating = Gating.of("layers");

    assertThat(gating.sets("layers")).isTrue();
    assertThat(gating.sets("patterns")).isFalse();
  }
}
