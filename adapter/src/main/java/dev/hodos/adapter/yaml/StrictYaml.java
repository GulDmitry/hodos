package dev.hodos.adapter.yaml;

import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.dataformat.yaml.YAMLMapper;

public final class StrictYaml {

  private final YAMLMapper mapper =
      YAMLMapper.builder()
          .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
          .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
          .build();

  public JsonNode read(String text) {
    return mapper.readTree(text);
  }

  public <T> T bind(JsonNode tree, Class<T> type) {
    return mapper.treeToValue(tree, type);
  }
}
