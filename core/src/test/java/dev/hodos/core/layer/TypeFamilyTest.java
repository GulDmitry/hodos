package dev.hodos.core.layer;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TypeFamilyTest {

  @Test
  void familyIsNamedInLowerCase() {
    assertThat(TypeFamily.TEMPORAL.label()).isEqualTo("temporal");
  }
}
