package dev.hodos.adapter.yaml;

import tools.jackson.core.StreamReadFeature;
import tools.jackson.dataformat.yaml.YAMLMapper;

public final class YamlMappers {

  private YamlMappers() {}

  public static YAMLMapper.Builder builder() {
    return YAMLMapper.builder().enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION);
  }

  public static YAMLMapper readingLayerFiles() {
    return builder().build();
  }
}
