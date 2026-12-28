package dev.hodos.adapter.nav;

import dev.hodos.adapter.yaml.StrictYaml;
import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.Metric;
import dev.hodos.core.nav.Threshold;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;
import tools.jackson.core.JacksonException;

public final class ThresholdFile {

  private final StrictYaml yaml = new StrictYaml();
  private final Path directory;

  public ThresholdFile(Path directory) {
    this.directory = directory;
  }

  /** The defect classes that have a threshold file, in name order. */
  public List<String> defects() {
    try (Stream<Path> files = Files.list(directory)) {
      return files
          .filter(Files::isRegularFile)
          .map(file -> file.getFileName().toString())
          .filter(name -> name.endsWith(".yml"))
          .map(name -> name.substring(0, name.length() - ".yml".length()))
          .sorted()
          .toList();
    } catch (IOException e) {
      throw new CaseException("Cannot list the threshold files in " + directory, e);
    }
  }

  public Threshold read(String defect) {
    Path file = directory.resolve(defect + ".yml");
    if (!Files.isRegularFile(file)) {
      throw new CaseException(
          "no threshold file " + file + " for the defect class `" + defect + "`; write it first");
    }
    Keys keys;
    try {
      keys = yaml.bind(yaml.read(Files.readString(file)), Keys.class);
    } catch (JacksonException e) {
      throw new CaseException(file + ": " + e.getOriginalMessage(), e);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
    Metric metric =
        Arrays.stream(Metric.values())
            .filter(each -> each.key().equalsIgnoreCase(String.valueOf(keys.metric())))
            .findFirst()
            .orElseThrow(() ->
                new CaseException(
                    file
                        + ": the key `metric` names none of: "
                        + Arrays.stream(Metric.values())
                            .map(Metric::key)
                            .collect(Collectors.joining(", "))));
    double rate =
        Optional.ofNullable(keys.rate())
            .filter(each -> each > 0 && each <= 1)
            .orElseThrow(() ->
                new CaseException(file + ": the key `rate` needs a share above 0, at most 1"));
    double change =
        Optional.ofNullable(keys.change())
            .orElseThrow(() -> new CaseException(file + ": names no `change`"));
    if (change >= 0) {
      throw new CaseException(file + ": the key `change` needs a drop below 0");
    }
    return new Threshold(defect, metric, rate, change);
  }

  private record Keys(@Nullable String metric, @Nullable Double rate, @Nullable Double change) {}
}
