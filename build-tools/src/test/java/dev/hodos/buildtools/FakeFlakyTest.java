package dev.hodos.buildtools;

import static org.assertj.core.api.Assertions.fail;

import org.junit.jupiter.api.Test;

class FakeFlakyTest {

  @Test
  void failsEveryRun() {
    fail("expected 2 but was 3");
  }
}
