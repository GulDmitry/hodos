package dev.hodos.adapter.config;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.Meaning;
import java.nio.file.Path;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

record MeaningKey(@Nullable Boolean gating, @Nullable Double floor) {

  private static final Meaning DEFAULTS = new Meaning(false, 0.9);

  Meaning read(Path file) {
    double read = Optional.ofNullable(floor).orElse(DEFAULTS.floor());
    if (read <= 0 || read > 1) {
      throw new ConfigurationException(
          file + ": key `meaning.floor` holds no number above 0 and at most 1");
    }
    return new Meaning(Optional.ofNullable(gating).orElse(DEFAULTS.gating()), read);
  }
}
