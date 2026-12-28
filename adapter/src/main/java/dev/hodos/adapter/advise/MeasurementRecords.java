package dev.hodos.adapter.advise;

import dev.hodos.adapter.yaml.StrictYaml;
import dev.hodos.core.advise.Measured;
import dev.hodos.core.config.ConfigurationException;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;

public final class MeasurementRecords {

  private static final String FOLDER = "docs/measurements/advise/";

  private final List<String> required =
      List.of("kind", "change", "error", "corpora", "hodos", "models", "seeds", "date");
  private final List<String> corpusKeys = List.of("name", "commit");
  private final StrictYaml yaml = new StrictYaml();
  private final ClassLoader loader;

  // The records are packed into the jar at their path in the repository, so the path printed is
  // the one to open.
  public MeasurementRecords(ClassLoader loader) {
    this.loader = loader;
  }

  public Optional<Measured> of(String kind) {
    String record = FOLDER + kind + ".yml";
    try (InputStream in = loader.getResourceAsStream(record)) {
      if (in == null) {
        return Optional.empty();
      }
      JsonNode tree = yaml.read(new String(in.readAllBytes(), StandardCharsets.UTF_8));
      Stream.concat(
              missing(tree, required, ""),
              tree.path("corpora")
                  .valueStream()
                  .flatMap(each -> missing(each, corpusKeys, "corpora.")))
          .findFirst()
          .ifPresent(key -> {
            throw new ConfigurationException(record + ": needs `" + key + "`");
          });
      Keys keys = yaml.bind(tree, Keys.class);
      if (!kind.equals(keys.kind()) || keys.error() < 0) {
        throw new ConfigurationException(
            record + ": needs `kind` " + kind + " and a standard `error` of at least 0");
      }
      return Optional.of(new Measured(kind, keys.change(), keys.error(), record));
    } catch (JacksonException e) {
      throw new ConfigurationException(record + ": " + e.getOriginalMessage(), e);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + record, e);
    }
  }

  private static Stream<String> missing(JsonNode tree, List<String> names, String prefix) {
    return names.stream()
        .filter(key ->
            !tree.hasNonNull(key) || (tree.path(key).isContainer() && tree.path(key).isEmpty()))
        .map(key -> prefix + key);
  }

  private record Corpus(String name, String commit) {}

  private record Keys(
      String kind,
      double change,
      double error,
      List<Corpus> corpora,
      String hodos,
      List<String> models,
      List<Integer> seeds,
      String date) {}
}
