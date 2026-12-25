package dev.hodos.check;

import dev.hodos.core.graph.Node;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

final class Containers {

  private static final Set<String> STORES =
      Set.of("database", "datastore", "data store", "queue", "broker", "cache", "storage");

  private Containers() {}

  static boolean external(Node node) {
    return tags(node).contains("external");
  }

  static boolean dataStore(Node node) {
    return tags(node).stream().anyMatch(STORES::contains);
  }

  private static List<String> tags(Node node) {
    return Arrays.stream(node.fields().getOrDefault("tags", "").split(","))
        .map(tag -> tag.strip().toLowerCase(Locale.ROOT))
        .collect(Collectors.toList());
  }
}
