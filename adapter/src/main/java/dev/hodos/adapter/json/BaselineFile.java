package dev.hodos.adapter.json;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.finding.FrozenFinding;
import dev.hodos.core.port.BaselineStore;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import org.jspecify.annotations.Nullable;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

public final class BaselineFile implements BaselineStore {

  private static final Comparator<FrozenFinding> ORDER =
      Comparator.comparing(FrozenFinding::path)
          .thenComparing(FrozenFinding::gate)
          .thenComparing(FrozenFinding::message);

  private final JsonMapper mapper =
      JsonMapper.builder()
          .enable(SerializationFeature.INDENT_OUTPUT)
          .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
          .build();
  private final Path file;

  public BaselineFile(Path root) {
    file = root.resolve("hodos-baseline.json");
  }

  @Override
  public List<FrozenFinding> read() {
    if (!Files.exists(file)) {
      return List.of();
    }
    try {
      Stored stored = mapper.readValue(StoredText.read(file), Stored.class);
      if (stored.findings() == null
          || stored.findings().stream().anyMatch(BaselineFile::isPartial)) {
        throw new ConfigurationException(file + ": an entry lacks its gate, path or message");
      }
      return List.copyOf(stored.findings());
    } catch (JacksonException e) {
      throw new ConfigurationException(file + ": " + e.getOriginalMessage(), e);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  @Override
  public void write(List<FrozenFinding> findings) {
    try {
      Files.writeString(
          file,
          mapper.writeValueAsString(new Stored(findings.stream().sorted(ORDER).toList())) + "\n");
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + file, e);
    }
  }

  private static boolean isPartial(@Nullable FrozenFinding entry) {
    return entry == null || entry.gate() == null || entry.path() == null || entry.message() == null;
  }

  private record Stored(@Nullable List<FrozenFinding> findings) {}
}
