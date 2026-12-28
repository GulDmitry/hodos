package dev.hodos.adapter.config;

import dev.hodos.core.config.ConfigurationException;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.regex.PatternSyntaxException;
import org.jspecify.annotations.Nullable;

final class KeyGlobs {

  private KeyGlobs() {}

  static List<String> read(@Nullable List<String> written, String key, Path file) {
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
