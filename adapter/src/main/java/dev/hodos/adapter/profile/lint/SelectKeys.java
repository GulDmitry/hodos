package dev.hodos.adapter.profile.lint;

import java.util.ArrayList;
import java.util.List;
import tools.jackson.databind.JsonNode;

final class SelectKeys {

  private static final String UNDER = "under-heading";
  private static final String PATTERN = "pattern";
  private static final String FIELDS = "fields";
  private static final String FRONT_MATTER = "front-matter";

  List<String> problems(JsonNode node, String at) {
    String select = node.path("select").asString();
    List<String> problems = new ArrayList<>();
    node.propertyNames().stream()
        .filter(key -> !every().contains(key) && !reads(select).contains(key))
        .forEach(key -> problems.add(unread(at + "/" + key, key, select)));
    node.path("id").propertyNames().stream()
        .filter(key -> reads(select).contains("id") && !idReads(select).contains(key))
        .forEach(key -> problems.add(unread(at + "/id/" + key, key, select)));
    JsonNode column = node.path("id").path("column");
    if (FRONT_MATTER.equals(select)
        && (column.isInt() || column.valueStream().anyMatch(JsonNode::isInt))) {
      problems.add(at + "/id/column: select `front-matter` names a key, never a position");
    }
    return problems;
  }

  private static String unread(String where, String key, String select) {
    return where + ": key `" + key + "` is not read by select `" + select + "`";
  }

  private static List<String> every() {
    return List.of("kind", "in", "select", "namespace");
  }

  private static List<String> reads(String select) {
    return switch (select) {
      case "heading" -> List.of("levels", UNDER, PATTERN);
      case "table-row", "field-table" -> List.of(UNDER, "id", FIELDS);
      case FRONT_MATTER -> List.of("id", FIELDS);
      case null, default -> List.of(UNDER, PATTERN);
    };
  }

  private static List<String> idReads(String select) {
    return switch (select) {
      case "table-row", FRONT_MATTER -> List.of("column", PATTERN);
      case "field-table" -> List.of("heading-pattern");
      case null, default -> List.of();
    };
  }
}
