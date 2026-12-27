package dev.hodos.core.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class OrgSettingsTest {

  @Test
  void gateIsGatingOnlyWhenTheTreeNamesIt() {
    OrgSettings settings =
        new OrgSettings(
            Optional.empty(), List.of(), List.of(), Optional.empty(), List.of(), List.of("copy"));

    assertThat(settings.isGating("copy")).isTrue();
    assertThat(settings.isGating("fields")).isFalse();
  }
}
