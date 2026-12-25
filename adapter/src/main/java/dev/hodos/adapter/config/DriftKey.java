package dev.hodos.adapter.config;

import dev.hodos.core.config.Drift;
import org.jspecify.annotations.Nullable;

record DriftKey(@Nullable Boolean gating) {

  Drift read() {
    return new Drift(Boolean.TRUE.equals(gating));
  }
}
