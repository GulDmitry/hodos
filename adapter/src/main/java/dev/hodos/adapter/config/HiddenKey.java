package dev.hodos.adapter.config;

import dev.hodos.core.config.Hidden;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

record HiddenKey(
    @Nullable Boolean gating, @Nullable List<String> cues, @Nullable List<String> files) {

  Hidden read() {
    Hidden defaults = Hidden.defaults();
    return new Hidden(
        Optional.ofNullable(gating).orElse(defaults.gating()),
        Optional.ofNullable(cues).orElse(defaults.cues()),
        Optional.ofNullable(files).orElse(defaults.files()));
  }
}
