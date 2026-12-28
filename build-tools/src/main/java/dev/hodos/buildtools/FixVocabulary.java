package dev.hodos.buildtools;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

final class FixVocabulary {

  private FixVocabulary() {}

  static String firstWord(String value) {
    return value.split("\\s+", 2)[0];
  }

  static <E extends Enum<E>> Optional<E> named(String name, Class<E> type) {
    return EnumSet.allOf(type).stream().filter(value -> value.toString().equals(name)).findFirst();
  }

  static <E extends Enum<E>> String list(Class<E> type) {
    return EnumSet.allOf(type).stream().map(Enum::toString).collect(Collectors.joining(", "));
  }

  static List<String> classes() {
    String name = "fix-classes.txt";
    try (InputStream in = FixTrailers.class.getResourceAsStream(name)) {
      return new String(Objects.requireNonNull(in).readAllBytes(), StandardCharsets.UTF_8)
          .lines()
          .filter(line -> !line.isBlank())
          .toList();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + name, e);
    }
  }
}
