package dev.hodos.adapter.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.config.ConfigurationException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class KeyGlobsTest {

  @Test
  void keyWithValidGlobsGivesThemAndKeyWithNoValueGivesNone() {
    assertThat(
            KeyGlobs.read(
                List.of("src/**/*.java", "docs/*.md"), "org.ignore", Path.of("hodos.yml")))
        .containsExactly("src/**/*.java", "docs/*.md");
    assertThat(KeyGlobs.read(null, "org.ignore", Path.of("hodos.yml"))).isEmpty();
  }

  @Test
  void keyHoldingNoGlobIsRefusedNamingFileKeyAndGlob() {
    assertThatThrownBy(() -> KeyGlobs.read(List.of("src/[a"), "org.ignore", Path.of("hodos.yml")))
        .isInstanceOf(ConfigurationException.class)
        .hasMessageContaining("hodos.yml: key `org.ignore` holds `src/[a`, no glob: ");
  }
}
