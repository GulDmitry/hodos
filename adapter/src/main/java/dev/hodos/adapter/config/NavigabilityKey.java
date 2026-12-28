package dev.hodos.adapter.config;

import dev.hodos.core.config.Navigability;
import java.nio.file.Path;
import org.jspecify.annotations.Nullable;

record NavigabilityKey(@Nullable Integer fanOut) {

  private static final Navigability DEFAULTS = new Navigability(50);

  Navigability read(Path file) {
    return new Navigability(
        ConfigurationReader.budget(fanOut, DEFAULTS.fanOut(), "navigability.fan-out", file));
  }
}
