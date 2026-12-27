package dev.hodos.core.config;

import java.util.List;

public record ContractLayers(
    List<String> openapi,
    List<String> migrations,
    List<String> entities,
    List<String> asyncapi,
    List<String> proto) {

  public ContractLayers {
    openapi = List.copyOf(openapi);
    migrations = List.copyOf(migrations);
    entities = List.copyOf(entities);
    asyncapi = List.copyOf(asyncapi);
    proto = List.copyOf(proto);
  }
}
