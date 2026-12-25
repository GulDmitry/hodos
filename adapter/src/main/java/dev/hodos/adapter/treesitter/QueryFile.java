package dev.hodos.adapter.treesitter;

import dev.hodos.core.graph.NodeKind;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

record QueryFile(
    String name, String language, NodeKind kind, String id, Map<String, String> fields) {

  private static final Pattern HEADER = Pattern.compile("^; ([a-z.]+): (\\S+)$", Pattern.MULTILINE);

  static QueryFile parse(String name, String text) {
    Map<String, String> header = new TreeMap<>();
    Map<String, String> fields = new TreeMap<>();
    Matcher lines = HEADER.matcher(text);
    while (lines.find()) {
      String key = lines.group(1);
      if (key.startsWith("field.")) {
        fields.put(key.substring("field.".length()), lines.group(2));
      } else {
        header.put(key, lines.group(2));
      }
    }
    return new QueryFile(
        name,
        required(header, "language", name),
        NodeKind.named(required(header, "kind", name), "query " + name),
        required(header, "id", name),
        fields);
  }

  private static String required(Map<String, String> header, String key, String name) {
    String value = header.get(key);
    if (value == null) {
      throw new IllegalArgumentException(
          "query " + name + " has no header line `; " + key + ": ...`");
    }
    return value;
  }
}
