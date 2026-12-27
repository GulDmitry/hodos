package dev.hodos.adapter.json;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.finding.Stamp;
import dev.hodos.core.port.StampStore;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

public final class StampsFile implements StampStore {

  private final JsonMapper mapper =
      JsonMapper.builder()
          .enable(SerializationFeature.INDENT_OUTPUT)
          .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
          .build();
  private final Path file;

  public StampsFile(Path root) {
    file = root.resolve("hodos-stamps.json");
  }

  @Override
  public Optional<List<Stamp>> read() {
    if (!Files.exists(file)) {
      return Optional.empty();
    }
    try {
      Stored stored = mapper.readValue(StoredText.read(file), Stored.class);
      if (stored.stamps() == null || stored.stamps().stream().anyMatch(StampsFile::isPartial)) {
        throw new ConfigurationException(file + ": a stamp lacks its ends, kind or fingerprint");
      }
      return Optional.of(List.copyOf(stored.stamps()));
    } catch (JacksonException e) {
      throw new ConfigurationException(file + ": " + e.getOriginalMessage(), e);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  @Override
  public void write(Collection<Stamp> stamps) {
    try {
      Files.writeString(
          file,
          mapper.writeValueAsString(new Stored(stamps.stream().sorted().distinct().toList()))
              + "\n");
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + file, e);
    }
  }

  private static boolean isPartial(@Nullable Stamp stamp) {
    return stamp == null
        || Stream.of(stamp.from(), stamp.kind(), stamp.to(), stamp.fingerprint())
            .anyMatch(Objects::isNull);
  }

  private record Stored(@Nullable List<Stamp> stamps) {}
}
