package dev.hodos.adapter.mcp;

import dev.hodos.core.index.Parameter;
import dev.hodos.core.index.Verb;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

record Definition(String name, String description, Map<String, Object> schema) {

  static final String CONTINUE = "continue";
  static final String PAGE_TOKENS = "page_tokens";
  static final String CHECK = "check";
  static final String SCOPE = "scope";
  static final String TASKS = "tasks";
  static final String TASK = "task";
  static final String ID = "id";
  static final int MOST_CARDS = 5;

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
    Map<String, Object> page =
        described(
            "integer",
            "The size of the answer's page in tokens; default the verb's cap, no maximum.");
    page.put("minimum", 1);
    properties.put(PAGE_TOKENS, page);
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

  static Definition tasks() {
    return new Definition(
        TASKS,
        "Lists the app index: one line per task a user can do in the application, its card id,"
            + " title and strongest effect. hodos calls nothing; you call the application. A task"
            + " marked outward or irreversible holds a step marked `confirm: human`: ask a person"
            + " before it. Next: `task` with the ids you need.",
        schema(
            Map.of(CONTINUE, described(STRING, "The continuation id a cut answer ends with.")),
            List.of()));
  }

  static Definition task() {
    Map<String, Object> id = described("array", "One to five card ids, as `tasks` lists them.");
    id.put("items", Map.of(TYPE, STRING));
    id.put("minItems", 1);
    id.put("maxItems", MOST_CARDS);
    return new Definition(
        TASK,
        "Returns task cards by id as their files hold them: preconditions, then numbered steps,"
            + " each naming its API operation or, where none covers it, its UI route, its effect"
            + " and a `confirm: human` mark where a person must agree first, then the step's WHEN"
            + " and THEN. hodos calls nothing. A card past the cap is cut and ends with a"
            + " continuation id. Next: call each step's operation yourself.",
        schema(
            Map.of(
                ID, id, CONTINUE, described(STRING, "The continuation id a cut answer ends with.")),
            List.of(ID)));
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
