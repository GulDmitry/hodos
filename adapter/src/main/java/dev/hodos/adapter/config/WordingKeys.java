package dev.hodos.adapter.config;

import dev.hodos.core.config.Wording;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

record WordingKeys(@Nullable List<String> markers) {

  boolean complete() {
    return markers != null;
  }

  Wording read(Wording defaults) {
    return new Wording(Optional.ofNullable(markers).orElse(defaults.markers()));
  }
}
