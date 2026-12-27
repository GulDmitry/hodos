package dev.hodos.adapter.openapi;

import dev.hodos.adapter.yaml.YamlMappers;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.dataformat.yaml.YAMLMapper;

final class PropertyLines {

  private static final Pattern PROPERTIES =
      Pattern.compile("components/schemas/([^/]+)/properties");

  private final YAMLMapper mapper = YamlMappers.readingLayerFiles();

  Map<String, Integer> of(String text) {
    Map<String, Integer> lines = new HashMap<>();
    List<String> path = new ArrayList<>();
    try (JsonParser parser = mapper.createParser(text)) {
      parser.nextToken();
      for (JsonToken token = parser.nextToken(); token != null; token = parser.nextToken()) {
        if (token == JsonToken.PROPERTY_NAME) {
          key(parser, path, lines);
        } else if (token == JsonToken.END_OBJECT && !path.isEmpty()) {
          path.removeLast();
        }
      }
    }
    return lines;
  }

  private static void key(JsonParser parser, List<String> path, Map<String, Integer> lines) {
    String key = parser.currentName();
    Matcher properties = PROPERTIES.matcher(String.join("/", path));
    if (properties.matches()) {
      lines.put(properties.group(1) + "." + key, parser.currentTokenLocation().getLineNr());
    }
    JsonToken value = parser.nextToken();
    if (value == JsonToken.START_OBJECT) {
      path.add(key);
    } else if (value == JsonToken.START_ARRAY) {
      parser.skipChildren();
    }
  }
}
