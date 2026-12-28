package dev.hodos.adapter.openapi;

import dev.hodos.adapter.yaml.YamlMappers;
import dev.hodos.core.graph.Span;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.core.TokenStreamLocation;
import tools.jackson.dataformat.yaml.YAMLMapper;

final class OperationSpans {

  private final YAMLMapper mapper = YamlMappers.readingLayerFiles();

  Map<String, Span> of(String file, String text) {
    Map<String, Span> spans = new TreeMap<>();
    try (JsonParser parser = mapper.createParser(text)) {
      parser.nextToken();
      while (parser.nextToken() == JsonToken.PROPERTY_NAME) {
        String key = parser.currentName();
        if (parser.nextToken() == JsonToken.START_OBJECT && "paths".equals(key)) {
          paths(parser, file, spans);
        } else {
          parser.skipChildren();
        }
      }
    }
    return spans;
  }

  private static void paths(JsonParser parser, String file, Map<String, Span> spans) {
    while (parser.nextToken() == JsonToken.PROPERTY_NAME) {
      String path = parser.currentName();
      if (parser.nextToken() == JsonToken.START_OBJECT) {
        while (parser.nextToken() == JsonToken.PROPERTY_NAME) {
          String method = parser.currentName().toUpperCase(Locale.ROOT);
          spans.put(method + " " + path, span(parser, file));
        }
      } else {
        parser.skipChildren();
      }
    }
  }

  private static Span span(JsonParser parser, String file) {
    int first = line(parser);
    parser.nextToken();
    return new Span(file, first, last(parser, first));
  }

  private static int last(JsonParser parser, int first) {
    int last = Math.max(first, line(parser));
    int depth = parser.currentToken().isStructStart() ? 1 : 0;
    while (depth > 0) {
      JsonToken token = parser.nextToken();
      if (token.isStructStart()) {
        depth++;
      } else if (token.isStructEnd()) {
        depth--;
      }
      if (token.isScalarValue()) {
        last = Math.max(last, end(parser));
      } else if (!token.isStructEnd()) {
        last = Math.max(last, line(parser));
      }
    }
    return last;
  }

  private static int end(JsonParser parser) {
    TokenStreamLocation after = parser.currentLocation();
    return after.getColumnNr() <= 1 ? after.getLineNr() - 1 : after.getLineNr();
  }

  private static int line(JsonParser parser) {
    return parser.currentTokenLocation().getLineNr();
  }
}
