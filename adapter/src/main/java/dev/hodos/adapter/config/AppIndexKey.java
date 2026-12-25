package dev.hodos.adapter.config;

import dev.hodos.core.config.AppIndexSettings;
import dev.hodos.core.config.ConfigurationException;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.regex.PatternSyntaxException;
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
        globs(outward, "app-index.outward", file),
        globs(irreversible, "app-index.irreversible", file));
  }

  private static List<String> globs(@Nullable List<String> written, String key, Path file) {
    List<String> globs = Optional.ofNullable(written).orElse(List.of());
    globs.forEach(glob -> {
      try {
        FileSystems.getDefault().getPathMatcher("glob:" + glob);
      } catch (PatternSyntaxException e) {
        throw new ConfigurationException(
            file + ": key `" + key + "` holds `" + glob + "`, no glob: " + e.getDescription(), e);
      }
    });
    return globs;
  }
}
