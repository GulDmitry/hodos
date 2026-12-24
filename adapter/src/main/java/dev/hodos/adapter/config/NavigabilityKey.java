package dev.hodos.adapter.config;

import dev.hodos.core.config.Navigability;
import java.nio.file.Path;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

record NavigabilityKey(@Nullable Boolean gating, @Nullable Integer fanOut) {

  private static final Navigability DEFAULTS = new Navigability(false, 50);

  Navigability read(Path file) {
    return new Navigability(
        Optional.ofNullable(gating).orElse(DEFAULTS.gating()),
        ConfigurationReader.budget(fanOut, DEFAULTS.fanOut(), "navigability.fan-out", file));
  }
}
