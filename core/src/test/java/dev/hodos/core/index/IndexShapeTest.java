package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class IndexShapeTest {

  @Test
  void shapeIsNamedInLowerCaseWithHyphenForEachUnderscore() {
    assertThat(IndexShape.GROUPED.label()).isEqualTo("grouped");
    assertThat(IndexShape.CAPABILITY_PREFIX.label()).isEqualTo("capability-prefix");
  }
}
