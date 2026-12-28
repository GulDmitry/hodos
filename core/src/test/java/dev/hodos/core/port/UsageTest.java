package dev.hodos.core.port;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class UsageTest {

  @Test
  void allInputAddsThePlainInputToWhatTheCacheWroteAndRead() {
    assertThat(new Usage(100, 7, 20, 3).allInput()).isEqualTo(123);
  }
}
