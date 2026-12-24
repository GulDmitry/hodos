package dev.hodos.adapter.mcp;

import dev.hodos.core.index.Parameter;
import dev.hodos.core.index.Verb;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

record Definition(String name, String description, Map<String, Object> schema) {

  static final String CONTINUE = "continue";
  static final String CHECK = "check";
  static final String SCOPE = "scope";

  private static final String STRING = "string";
  private static final String TYPE = "type";

  static Definition of(Verb verb, Surface surface) {
    Map<String, Object> properties = new LinkedHashMap<>();
    verb.schema()
        .forEach(parameter -> properties.put(parameter.name(), property(verb, parameter, surface)));
    properties.put(
        CONTINUE,
        described(
            STRING,
            "The continuation id a cut answer ends with, given beside the same arguments."));
    return new Definition(
        verb.label(),
        verb.description(),
        schema(
            properties,
            verb.schema().stream().filter(Parameter::required).map(Parameter::name).toList()));
  }

  static Definition checking() {
    return new Definition(
        CHECK,
        "Runs every deterministic gate and returns the findings inside a file, a node or a folder"
            + " of the tree, one per line as `hodos check` prints them: path, line, message, gate."
            + " Call it on the change folder you wrote before you hand it over. Next: fix each"
            + " finding and check again.",
        schema(
            Map.of(
                SCOPE,
                described(STRING, "A path inside the tree, a file or a folder, or a node id.")),
            List.of(SCOPE)));
  }

  private static Map<String, Object> property(Verb verb, Parameter parameter, Surface surface) {
    Map<String, Object> property =
        described(parameter.many() ? "array" : STRING, parameter.description());
    if (parameter.many()) {
      property.put("items", Map.of(TYPE, STRING));
      property.put("minItems", 1);
      property.put("maxItems", verb.most());
    }
    List<String> values =
        switch (parameter.domain()) {
          case TEXT -> List.of();
          case NODE_KIND -> surface.nodeKinds();
          case EDGE_KIND -> surface.edgeKinds();
        };
    if (!values.isEmpty()) {
      property.put("enum", values);
    }
    return property;
  }

  private static Map<String, Object> described(String type, String description) {
    Map<String, Object> property = new LinkedHashMap<>();
    property.put(TYPE, type);
    property.put("description", description);
    return property;
  }

  private static Map<String, Object> schema(Map<String, Object> properties, List<String> required) {
    Map<String, Object> schema = new LinkedHashMap<>();
    schema.put(TYPE, "object");
    schema.put("properties", properties);
    if (!required.isEmpty()) {
      schema.put("required", required);
    }
    return schema;
  }
}
