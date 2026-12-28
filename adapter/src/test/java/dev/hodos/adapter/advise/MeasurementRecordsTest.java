package dev.hodos.adapter.advise;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.advise.Measured;
import dev.hodos.core.config.ConfigurationException;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MeasurementRecordsTest {

  @Test
  void recordNamingWhatItRanOnIsReadAsTheKindsMeasurement(@TempDir Path root) throws IOException {
    Path folder = Files.createDirectories(root.resolve("docs/measurements/advise"));
    Files.writeString(
        folder.resolve("flatten-index.yml"),
        "{kind: flatten-index, change: 0.12, error: 0.04, corpora: [{name: jagt, commit: abc1234},"
            + " {name: custom, commit: private}], hodos: def5678, models: [small], seeds: [1, 2],"
            + " date: 2026-12-01}\n");

    try (URLClassLoader loader = new URLClassLoader(new URL[] {root.toUri().toURL()}, null)) {
      assertThat(new MeasurementRecords(loader).of("flatten-index"))
          .hasValue(
              new Measured(
                  "flatten-index", 0.12, 0.04, "docs/measurements/advise/flatten-index.yml"));
    }
  }

  @Test
  void recordWhoseStandardErrorIsZeroIsRead(@TempDir Path root) throws IOException {
    Path folder = Files.createDirectories(root.resolve("docs/measurements/advise"));
    Files.writeString(
        folder.resolve("flatten-index.yml"),
        "{kind: flatten-index, change: 0.1, error: 0, corpora: [{name: jagt, commit: a1}],"
            + " hodos: b2, models: [small], seeds: [1], date: 2026-12-01}\n");

    try (URLClassLoader loader = new URLClassLoader(new URL[] {root.toUri().toURL()}, null)) {
      assertThat(new MeasurementRecords(loader).of("flatten-index")).isPresent();
    }
  }

  @Test
  void kindWithNoRecordIsNotMeasured(@TempDir Path root) throws IOException {
    try (URLClassLoader loader = new URLClassLoader(new URL[] {root.toUri().toURL()}, null)) {
      assertThat(new MeasurementRecords(loader).of("flatten-index")).isEmpty();
    }
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "{kind: flatten-index, change: 0.1, error: 0.1, corpora: [{name: jagt, commit: a1}],"
            + " models: [small], seeds: [1], date: 2026-12-01} | `hodos`",
        "{kind: flatten-index, change: 0.1, error: 0.1, corpora: [{name: jagt}], hodos: b2,"
            + " models: [small], seeds: [1], date: 2026-12-01} | `corpora.commit`",
        "{kind: flatten-index, change: 0.1, error: 0.1, corpora: [{name: jagt, commit: a1}],"
            + " hodos: b2, models: [], seeds: [1], date: 2026-12-01} | `models`",
        "{kind: one-source, change: 0.1, error: 0.1, corpora: [{name: jagt, commit: a1}],"
            + " hodos: b2, models: [small], seeds: [1], date: 2026-12-01} | `kind` flatten-index",
        "{kind: flatten-index, change: 0.1, error: -0.1, corpora: [{name: jagt, commit: a1}],"
            + " hodos: b2, models: [small], seeds: [1], date: 2026-12-01} | at least 0"
      })
  void recordMissingWhatItRanOnIsRefusedNamingTheKey(String record, String key, @TempDir Path root)
      throws IOException {
    Path folder = Files.createDirectories(root.resolve("docs/measurements/advise"));
    Files.writeString(folder.resolve("flatten-index.yml"), record);

    try (URLClassLoader loader = new URLClassLoader(new URL[] {root.toUri().toURL()}, null)) {
      assertThatThrownBy(() -> new MeasurementRecords(loader).of("flatten-index"))
          .isInstanceOf(ConfigurationException.class)
          .hasMessageContaining(key);
    }
  }
}
