package dev.hodos.adapter.config;

import dev.hodos.core.config.ConfigurationException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DatabindException;
import tools.jackson.databind.exc.UnrecognizedPropertyException;

final class KeyFailures {

  private KeyFailures() {}

  static ConfigurationException of(JacksonException e, Path file, Supplier<List<String>> known) {
    return switch (e) {
      case UnrecognizedPropertyException unknown -> unknownKey(unknown, file, known);
      case DatabindException shape -> wrongShape(shape, file);
      case null, default -> new ConfigurationException(file + ": " + e.getOriginalMessage(), e);
    };
  }

  private static ConfigurationException unknownKey(
      UnrecognizedPropertyException e, Path file, Supplier<List<String>> known) {
    List<String> owners =
        e.getPath().stream()
            .map(JacksonException.Reference::getPropertyName)
            .filter(Objects::nonNull)
            .filter(name -> !name.equals(e.getPropertyName()))
            .toList();
    boolean old = "gating".equals(e.getPropertyName()) && !owners.isEmpty();
    if (old || "drift".equals(e.getPropertyName())) {
      return new ConfigurationException(
          file
              + ": key `"
              + Stream.concat(owners.stream(), Stream.of(e.getPropertyName()))
                  .collect(Collectors.joining("."))
              + "` is no key; the top-level key `gating` lists the gates",
          e);
    }
    return new ConfigurationException(
        file
            + ": key `"
            + e.getPropertyName()
            + "` is not one hodos knows; it knows: "
            + String.join(", ", known.get()),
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
}
