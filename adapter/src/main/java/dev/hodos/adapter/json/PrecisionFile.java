package dev.hodos.adapter.json;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.finding.Precision;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

public final class PrecisionFile {

  private final JsonMapper mapper =
      JsonMapper.builder().enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).build();
  private final Path file;

  public PrecisionFile(Path root) {
    file = root.resolve("hodos-model-check.json");
  }

  public List<Precision> read() {
    if (!Files.exists(file)) {
      return List.of();
    }
    try {
      List<@Nullable Entry> checks =
          Objects.requireNonNullElse(
              mapper.readValue(StoredText.read(file), Stored.class).checks(), List.of());
      if (checks.isEmpty() || !checks.stream().allMatch(PrecisionFile::isWhole)) {
        throw new ConfigurationException(
            file
                + ": an entry lacks its model, prompt, recall or precision, or holds a share"
                + " outside 0 to 1");
      }
      return checks.stream().map(entry -> Objects.requireNonNull(entry).read()).toList();
    } catch (JacksonException e) {
      throw new ConfigurationException(file + ": " + e.getOriginalMessage(), e);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  private static boolean isWhole(@Nullable Entry entry) {
    return entry != null
        && entry.model() != null
        && entry.prompt() != null
        && Stream.of(entry.recall(), entry.precision())
            .allMatch(share -> share != null && share >= 0 && share <= 1);
  }

  private record Stored(@Nullable List<@Nullable Entry> checks) {}

  private record Entry(
      @Nullable String model,
      @Nullable String prompt,
      @Nullable Double recall,
      @Nullable Double precision) {

    Precision read() {
      return new Precision(
          Objects.requireNonNull(model),
          Objects.requireNonNull(prompt),
          Objects.requireNonNull(recall),
          Objects.requireNonNull(precision));
    }
  }
}
