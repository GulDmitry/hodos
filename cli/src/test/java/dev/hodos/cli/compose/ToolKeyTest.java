package dev.hodos.cli.compose;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ToolKeyTest {

  @Test
  void theToolKeyIsTheBuildsDigestAndTheJavaFeatureVersion() {
    String key = new ToolKey().value();

    assertThat(key).matches("[0-9a-f]{64}-" + Runtime.version().feature());
  }
}
