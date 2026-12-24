package dev.hodos.adapter.config;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.SourceCode;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.regex.PatternSyntaxException;
import org.jspecify.annotations.Nullable;

record CodeKey(
    @Nullable List<String> sources,
    @Nullable Map<String, List<String>> governs,
    @Nullable List<SymbolKey> symbols) {

  SourceCode read(Path file) {
    SortedMap<String, String> exempt = new TreeMap<>();
    Optional.ofNullable(symbols)
        .orElse(List.of())
        .forEach(symbol -> {
          String word = Optional.ofNullable(symbol).map(SymbolKey::word).orElse("");
          if (word.isBlank()) {
            throw new ConfigurationException(file + ": a symbol exemption names no word");
          }
          exempt.put(word, symbol.reason(file));
        });
    SortedMap<String, List<String>> globs = new TreeMap<>();
    Optional.ofNullable(governs)
        .orElse(Map.of())
        .forEach((capability, each) -> globs.put(capability, globs(capability, each, file)));
    return new SourceCode(
        values(Optional.ofNullable(sources).orElse(List.of("src/main/java")), "code.sources", file),
        globs,
        exempt);
  }

  private static List<String> globs(String capability, @Nullable List<String> globs, Path file) {
    List<String> read = values(globs, "code.governs." + capability, file);
    read.forEach(glob -> {
      try {
        FileSystems.getDefault().getPathMatcher("glob:" + glob);
      } catch (PatternSyntaxException e) {
        throw new ConfigurationException(
            file + ": governs glob `" + glob + "` is no glob: " + e.getDescription(), e);
      }
    });
    return read;
  }

  private static List<String> values(@Nullable List<String> values, String key, Path file) {
    if (values == null) {
      throw new ConfigurationException(file + ": key `" + key + "` holds no value");
    }
    return List.copyOf(values);
  }

  private record SymbolKey(@Nullable String word, @Nullable String reason) {

    String reason(Path file) {
      if (reason == null || reason.isBlank()) {
        throw new ConfigurationException(
            file + ": symbol exemption `" + word + "` names no reason");
      }
      return reason;
    }
  }
}
