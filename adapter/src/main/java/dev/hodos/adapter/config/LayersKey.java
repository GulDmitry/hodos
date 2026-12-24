package dev.hodos.adapter.config;

import java.nio.file.Path;
import java.util.List;
import org.jspecify.annotations.Nullable;

record LayersKey(@Nullable List<String> openapi) {

  List<String> openapi(Path file) {
    return openapi == null ? List.of() : CodeKey.globs("layers.openapi", openapi, file);
  }
}
