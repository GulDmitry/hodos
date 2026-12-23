package dev.hodos.core.graph;

import java.util.Arrays;
import java.util.Locale;

final class KindNames {

  private KindNames() {}

  static <K extends Enum<K>> K named(K[] kinds, String name, String source) {
    return Arrays.stream(kinds)
        .filter(kind -> label(kind).equals(name))
        .findFirst()
        .orElseThrow(() -> new UnknownKindException(name, source));
  }

  static String label(Enum<?> kind) {
    return kind.name().toLowerCase(Locale.ROOT).replace('_', '-');
  }
}
