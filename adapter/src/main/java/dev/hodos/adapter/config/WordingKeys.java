package dev.hodos.adapter.config;

import dev.hodos.core.config.Wording;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import org.jspecify.annotations.Nullable;

record WordingKeys(@Nullable List<String> markers, @Nullable Map<String, List<String>> smells) {

  boolean complete() {
    return markers != null && smells != null;
  }

  Wording read(Wording defaults) {
    return new Wording(
        Optional.ofNullable(markers).orElse(defaults.markers()),
        Optional.ofNullable(smells)
            .<SortedMap<String, List<String>>>map(TreeMap::new)
            .orElse(defaults.smells()));
  }
}
