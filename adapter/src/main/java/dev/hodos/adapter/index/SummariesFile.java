package dev.hodos.adapter.index;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.Reach;
import dev.hodos.core.index.GeneratedSummary;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

public final class SummariesFile {

  private final JsonMapper mapper = IndexJson.mapper();
  private final Path file;

  public SummariesFile(Path root) {
    this(root, Reach.SUMMARIES);
  }

  public SummariesFile(Path root, String relative) {
    file = root.resolve(relative);
  }

  public void write(List<GeneratedSummary> summaries) {
    try {
      Files.createDirectories(file.getParent());
      Files.writeString(file, mapper.writeValueAsString(summaries) + "\n");
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot write " + file, e);
    }
  }

  public List<GeneratedSummary> read() {
    if (!Files.isRegularFile(file)) {
      return List.of();
    }
    List<GeneratedSummary> read;
    try {
      read = mapper.readValue(Files.readString(file), new TypeReference<>() {});
    } catch (JacksonException e) {
      throw new ConfigurationException(file + " holds no list of generated summaries", e);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
    Set<String> seen = new HashSet<>();
    read.forEach(summary -> {
      if (!seen.add(summary.id())) {
        throw new ConfigurationException(file + " holds `" + summary.id() + "` twice");
      }
      if (summary.text().contains("\n")) {
        throw new ConfigurationException(
            file + " holds a summary of `" + summary.id() + "` over more than one line");
      }
    });
    return read;
  }
}
