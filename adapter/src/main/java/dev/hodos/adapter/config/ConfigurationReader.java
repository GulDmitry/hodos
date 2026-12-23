package dev.hodos.adapter.config;

import dev.hodos.adapter.profile.Profiles;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.ConfigurationException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;
import tools.jackson.core.JacksonException;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.DatabindException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.exc.UnrecognizedPropertyException;
import tools.jackson.dataformat.yaml.YAMLMapper;

public final class ConfigurationReader {

  private static final String FILE = "hodos.yml";

  private final YAMLMapper mapper =
      YAMLMapper.builder()
          .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
          .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
          .build();
  private final Profiles profiles;

  public ConfigurationReader(Profiles profiles) {
    this.profiles = profiles;
  }

  public Configuration read(Path root) {
    Path file = root.resolve(FILE);
    Optional<Keys> keys = Files.exists(file) ? parse(file) : Optional.empty();
    return new Configuration(
        keys.flatMap(set -> Optional.ofNullable(set.profile())).orElseGet(profiles::defaultName));
  }

  private Optional<Keys> parse(Path file) {
    try {
      return bind(mapper.readTree(Files.readString(file)), file);
    } catch (UnrecognizedPropertyException e) {
      throw unknownKey(e, file);
    } catch (DatabindException e) {
      throw wrongShape(e, file);
    } catch (JacksonException e) {
      throw new ConfigurationException(file + ": " + e.getOriginalMessage(), e);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  private Optional<Keys> bind(JsonNode tree, Path file) {
    if (tree.isMissingNode() || tree.isNull()) {
      return Optional.empty();
    }
    tree.properties().stream()
        .filter(entry -> entry.getValue().isNull())
        .findFirst()
        .ifPresent(entry -> {
          throw new ConfigurationException(file + ": key `" + entry.getKey() + "` holds no value");
        });
    return Optional.of(mapper.treeToValue(tree, Keys.class));
  }

  private static ConfigurationException unknownKey(UnrecognizedPropertyException e, Path file) {
    return new ConfigurationException(
        file
            + ": key `"
            + e.getPropertyName()
            + "` is not one hodos knows; it knows: "
            + e.getKnownPropertyIds().stream()
                .map(String::valueOf)
                .sorted()
                .collect(Collectors.joining(", ")),
        e);
  }

  private static ConfigurationException wrongShape(DatabindException e, Path file) {
    return new ConfigurationException(
        file
            + e.getPath().stream()
                .findFirst()
                .map(
                    key -> ": key `" + key.getPropertyName() + "` holds a value of the wrong shape")
                .orElse(": holds no mapping of keys to values"),
        e);
  }

  private record Keys(@Nullable String profile) {}
}
