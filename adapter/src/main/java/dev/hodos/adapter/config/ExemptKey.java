package dev.hodos.adapter.config;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.Exemption;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.regex.PatternSyntaxException;
import org.jspecify.annotations.Nullable;

record ExemptKey(@Nullable String path, @Nullable List<String> gates, @Nullable String reason) {

  Exemption read(Path file, List<String> known) {
    if (path == null || path.isBlank()) {
      throw new ConfigurationException(file + ": an exemption names no path");
    }
    if (reason == null || reason.isBlank()) {
      throw new ConfigurationException(file + ": exemption `" + path + "` names no reason");
    }
    try {
      FileSystems.getDefault().getPathMatcher("glob:" + path);
    } catch (PatternSyntaxException e) {
      throw new ConfigurationException(
          file + ": exemption `" + path + "` is no glob: " + e.getDescription(), e);
    }
    List<String> named = Optional.ofNullable(gates).orElse(List.of());
    known(file.toString(), path, named, known);
    return new Exemption(path, named, reason);
  }

  static void known(String source, String path, List<String> named, List<String> known) {
    named.stream()
        .filter(gate -> !known.contains(gate))
        .findFirst()
        .ifPresent(gate -> {
          throw new ConfigurationException(
              source
                  + ": exemption `"
                  + path
                  + "` names the gate `"
                  + gate
                  + "`, not one hodos has; it has: "
                  + String.join(", ", known));
        });
  }
}
