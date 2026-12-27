package dev.hodos.adapter.config;

import dev.hodos.core.config.AppIndexSettings;
import dev.hodos.core.config.ConfigurationException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

record AppIndexKey(
    @Nullable String path, @Nullable List<String> outward, @Nullable List<String> irreversible) {

  AppIndexSettings read(Path file) {
    AppIndexSettings defaults = AppIndexSettings.defaults();
    if (path != null && path.isBlank()) {
      throw new ConfigurationException(file + ": key `app-index.path` holds no folder");
    }
    return new AppIndexSettings(
        Optional.ofNullable(path).orElse(defaults.path()),
        KeyGlobs.read(outward, "app-index.outward", file),
        KeyGlobs.read(irreversible, "app-index.irreversible", file));
  }
}
