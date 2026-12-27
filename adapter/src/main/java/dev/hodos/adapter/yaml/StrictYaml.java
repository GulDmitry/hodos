package dev.hodos.adapter.yaml;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.dataformat.yaml.YAMLMapper;

public final class StrictYaml {

  private final YAMLMapper mapper =
      YamlMappers.builder()
          .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
          .propertyNamingStrategy(PropertyNamingStrategies.KEBAB_CASE)
          .build();

  public JsonNode read(String text) {
    return mapper.readTree(text);
  }

  public JsonNode tree(Object value) {
    return mapper.valueToTree(value);
  }

  public String write(JsonNode tree) {
    return mapper.writeValueAsString(tree);
  }

  public <T> T bind(JsonNode tree, Class<T> type) {
    return mapper.treeToValue(tree, type);
  }
}
