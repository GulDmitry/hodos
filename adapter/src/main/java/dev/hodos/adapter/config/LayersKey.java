package dev.hodos.adapter.config;

import dev.hodos.core.config.CopyLayers;
import dev.hodos.core.config.Layers;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.jspecify.annotations.Nullable;

record LayersKey(
    @Nullable List<String> openapi,
    @Nullable List<String> migrations,
    @Nullable List<String> entities,
    @Nullable List<String> asyncapi,
    @Nullable List<String> proto,
    @Nullable List<String> graphql,
    @Nullable List<String> processes,
    @Nullable List<String> scip,
    @Nullable List<String> catalogs,
    @Nullable List<String> routes) {

  static Layers read(
      @Nullable CodeKey code,
      @Nullable LayersKey layers,
      @Nullable List<String> rules,
      @Nullable List<String> locales,
      @Nullable Map<String, String> concepts,
      Path file) {
    LayersKey read =
        Optional.ofNullable(layers)
            .orElseGet(
                () -> new LayersKey(null, null, null, null, null, null, null, null, null, null));
    return new Layers(
        Optional.ofNullable(code).orElseGet(() -> new CodeKey(null, null, null)).read(file),
        globs("layers.openapi", read.openapi, file),
        globs("layers.migrations", read.migrations, file),
        globs("layers.entities", read.entities, file),
        globs("layers.asyncapi", read.asyncapi, file),
        globs("layers.proto", read.proto, file),
        globs("layers.graphql", read.graphql, file),
        globs("layers.processes", read.processes, file),
        globs("layers.scip", read.scip, file),
        new CopyLayers(
            globs("layers.catalogs", read.catalogs, file),
            globs("layers.routes", read.routes, file),
            Optional.ofNullable(locales).orElse(List.of()),
            concepts == null ? new TreeMap<>() : new TreeMap<>(concepts)),
        globs("rules", rules, file));
  }

  private static List<String> globs(String key, @Nullable List<String> globs, Path file) {
    return globs == null ? List.of() : CodeKey.globs(key, globs, file);
  }
}
