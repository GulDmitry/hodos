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

  private static final String ADVISE = "advise";
  private static final String MODEL = "model";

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

  /** The advice kinds that have a threshold file under {@code advise/}, in name order. */
  public List<String> advice() {
    Path folder = directory.resolve(ADVISE);
    if (!Files.isDirectory(folder)) {
      return List.of();
    }
    return new ThresholdFile(folder).defects();
  }

  /** The threshold of an advice kind: applying its recommendation must raise the metric. */
  public Threshold readAdvice(String kind) {
    Path file = directory.resolve(ADVISE).resolve(kind + ".yml");
    if (!Files.isRegularFile(file)) {
      throw new CaseException(
          "no threshold file " + file + " for the advice kind `" + kind + "`; write it first");
    }
    return read(file, kind, true);
  }

  /**
   * The threshold a model run reads: {@code model/<class>.yml} when it exists, else the class's.
   */
  public Threshold readModel(String defect) {
    Path file = directory.resolve(MODEL).resolve(defect + ".yml");
    return Files.isRegularFile(file) ? read(file, defect, false) : read(defect);
  }

  public Threshold read(String defect) {
    Path file = directory.resolve(defect + ".yml");
    if (!Files.isRegularFile(file)) {
      throw new CaseException(
          "no threshold file " + file + " for the defect class `" + defect + "`; write it first");
    }
    return read(file, defect, false);
  }

  private Threshold read(Path file, String defect, boolean rises) {
    Keys keys;
    try {
      keys = yaml.bind(yaml.read(Files.readString(file)), Keys.class);
    } catch (JacksonException e) {
      throw new CaseException(file + ": " + e.getOriginalMessage(), e);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
    return new Threshold(defect, metric(file, keys), rate(file, keys), change(file, keys, rises));
  }

  private static Metric metric(Path file, Keys keys) {
    return Arrays.stream(Metric.values())
        .filter(each -> each.key().equalsIgnoreCase(String.valueOf(keys.metric())))
        .findFirst()
        .orElseThrow(() ->
            new CaseException(
                file
                    + ": the key `metric` names none of: "
                    + Arrays.stream(Metric.values())
                        .map(Metric::key)
                        .collect(Collectors.joining(", "))));
  }

  private static double rate(Path file, Keys keys) {
    return Optional.ofNullable(keys.rate())
        .filter(each -> each > 0 && each <= 1)
        .orElseThrow(
            () -> new CaseException(file + ": the key `rate` needs a share above 0, at most 1"));
  }

  private static double change(Path file, Keys keys, boolean rises) {
    double change =
        Optional.ofNullable(keys.change())
            .orElseThrow(() -> new CaseException(file + ": names no `change`"));
    if (rises && change <= 0) {
      throw new CaseException(file + ": the key `change` needs a rise above 0");
    }
    if (!rises && change >= 0) {
      throw new CaseException(file + ": the key `change` needs a drop below 0");
    }
    return change;
  }

  private record Keys(@Nullable String metric, @Nullable Double rate, @Nullable Double change) {}
}
