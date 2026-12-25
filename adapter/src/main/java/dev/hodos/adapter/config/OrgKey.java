package dev.hodos.adapter.config;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.OrgSettings;
import dev.hodos.core.org.Context;
import dev.hodos.core.org.Mount;
import dev.hodos.core.org.Store;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.PatternSyntaxException;
import org.jspecify.annotations.Nullable;

record OrgKey(
    @Nullable String model,
    @Nullable Map<String, MountKey> mounts,
    @Nullable Map<String, List<String>> contexts,
    @Nullable String out,
    @Nullable List<String> ignore,
    @Nullable List<String> gating) {

  static final List<String> ADVISORY = List.of("architecture", "layers", "patterns");

  OrgSettings read(Path file) {
    blank(model, "org.model", file);
    blank(out, "org.out", file);
    List<String> ignored = globs(ignore, "org.ignore", file);
    List<Mount> mounted =
        Optional.ofNullable(mounts).orElse(Map.of()).entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .map(entry -> entry.getValue().read(entry.getKey(), file))
            .toList();
    List<Context> contextual =
        Optional.ofNullable(contexts).orElse(Map.of()).entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .map(entry -> new Context(entry.getKey(), Store.BUSINESS, entry.getValue()))
            .toList();
    List<String> gated = Optional.ofNullable(gating).orElse(List.of());
    gated.stream()
        .filter(gate -> !ADVISORY.contains(gate))
        .findFirst()
        .ifPresent(gate -> {
          throw new ConfigurationException(
              file + ": key `org.gating` names `" + gate + "`, none of " + ADVISORY);
        });
    return new OrgSettings(
        Optional.ofNullable(model), mounted, contextual, Optional.ofNullable(out), ignored, gated);
  }

  private static void blank(@Nullable String value, String key, Path file) {
    if (value != null && value.isBlank()) {
      throw new ConfigurationException(file + ": key `" + key + "` holds no text");
    }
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

  record MountKey(@Nullable String path, @Nullable String module, @Nullable String reason) {

    Mount read(String id, Path file) {
      if (path == null || path.isBlank()) {
        throw new ConfigurationException(
            file + ": key `org.mounts." + id + ".path` holds no folder");
      }
      blank(module, "org.mounts." + id + ".module", file);
      blank(reason, "org.mounts." + id + ".reason", file);
      return new Mount(
          id, path, Optional.ofNullable(module), Optional.empty(), Optional.ofNullable(reason));
    }
  }
}
