package dev.hodos.core.change;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ChangeTest {

  @Test
  void changeKindIsNamedInLowerCase() {
    assertThat(Change.Kind.RENAMED.label()).isEqualTo("renamed");
  }
}
