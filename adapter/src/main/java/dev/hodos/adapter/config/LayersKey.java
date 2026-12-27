package dev.hodos.adapter.config;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.Layers;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.jspecify.annotations.Nullable;

final class LayersKey {

  private LayersKey() {}

  static Layers read(
      @Nullable CodeKey code,
      @Nullable Map<String, @Nullable List<String>> layers,
      @Nullable List<String> rules,
      @Nullable List<String> locales,
      @Nullable Map<String, String> concepts,
      Path file) {
    TreeMap<String, List<String>> globs = new TreeMap<>();
    Optional.ofNullable(layers)
        .orElse(Map.of())
        .forEach((id, each) -> {
          if (!LayerIds.all().contains(id)) {
            throw new ConfigurationException(
                file
                    + ": key `layers."
                    + id
                    + "` is not a layer hodos knows; it knows: "
                    + String.join(", ", LayerIds.all().stream().sorted().toList()));
          }
          globs.put(id, each == null ? List.of() : CodeKey.globs("layers." + id, each, file));
        });
    return new Layers(
        Optional.ofNullable(code).orElseGet(() -> new CodeKey(null, null, null)).read(file),
        globs,
        rules == null ? List.of() : CodeKey.globs("rules", rules, file),
        Optional.ofNullable(locales).orElse(List.of()),
        concepts == null ? new TreeMap<>() : new TreeMap<>(concepts));
  }
}
