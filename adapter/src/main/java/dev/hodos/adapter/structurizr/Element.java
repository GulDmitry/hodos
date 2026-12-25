package dev.hodos.adapter.structurizr;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.jspecify.annotations.Nullable;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;

/** One JSON object of a workspace export with the lines it spans; arrays of objects are kept. */
record Element(int first, int last, Map<String, String> scalars, Map<String, List<Element>> lists) {

  Optional<String> scalar(String name) {
    return Optional.ofNullable(scalars.get(name));
  }

  List<Element> list(String name) {
    return lists.getOrDefault(name, List.of());
  }

  Map<String, String> properties() {
    return list("properties#").stream().findFirst().map(Element::scalars).orElse(Map.of());
  }

  static Element read(JsonParser parser) {
    int first = parser.currentTokenLocation().getLineNr();
    Map<String, String> scalars = new TreeMap<>();
    Map<String, List<Element>> lists = new TreeMap<>();
    int last = first;
    while (parser.nextToken() == JsonToken.PROPERTY_NAME) {
      String name = parser.currentName();
      last = Math.max(last, value(parser, name, scalars, lists));
    }
    return new Element(
        first, Math.max(last, parser.currentTokenLocation().getLineNr()), scalars, lists);
  }

  private static int value(
      JsonParser parser,
      String name,
      Map<String, String> scalars,
      Map<String, List<Element>> lists) {
    JsonToken token = parser.nextToken();
    if (token == JsonToken.START_OBJECT) {
      Element child = read(parser);
      lists.computeIfAbsent(name + "#", _ -> new ArrayList<>()).add(child);
      return child.last();
    }
    if (token == JsonToken.START_ARRAY) {
      return array(parser, name, scalars, lists);
    }
    scalars.put(name, parser.getValueAsString());
    return parser.currentTokenLocation().getLineNr();
  }

  private static int array(
      JsonParser parser,
      String name,
      Map<String, String> scalars,
      Map<String, List<Element>> lists) {
    int last = parser.currentTokenLocation().getLineNr();
    @Nullable JsonToken token = parser.nextToken();
    while (token != null && token != JsonToken.END_ARRAY) {
      if (token == JsonToken.START_OBJECT) {
        Element child = read(parser);
        lists.computeIfAbsent(name, _ -> new ArrayList<>()).add(child);
        last = child.last();
      } else if (token == JsonToken.START_ARRAY) {
        parser.skipChildren();
      } else {
        scalars.merge(name, parser.getValueAsString(), (a, b) -> a + "," + b);
      }
      token = parser.nextToken();
    }
    return Math.max(last, parser.currentTokenLocation().getLineNr());
  }
}
