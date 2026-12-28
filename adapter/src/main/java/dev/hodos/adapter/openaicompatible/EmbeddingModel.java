package dev.hodos.adapter.openaicompatible;

import dev.hodos.adapter.http.Http;
import dev.hodos.adapter.http.ModelEndpoint;
import dev.hodos.core.config.ModelSettings;
import dev.hodos.core.port.Embedder;
import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

public final class EmbeddingModel implements Embedder {

  private final JsonMapper mapper = JsonMapper.builder().build();
  private final ModelEndpoint endpoint;
  private final Map<String, String> headers = new TreeMap<>();
  private final String name;
  private final Duration within;

  public EmbeddingModel(Http http, ModelSettings settings, Access access) {
    endpoint =
        new ModelEndpoint(
            http,
            URI.create(
                settings.endpoint().orElseThrow().toString().replaceFirst("/+$", "")
                    + "/embeddings"),
            access.key());
    name = settings.name();
    within = access.within();
    headers.put("Content-Type", "application/json");
    access.key().ifPresent(value -> headers.put("Authorization", "Bearer " + value));
  }

  @Override
  public List<Double> embed(String text) {
    String body =
        mapper.writeValueAsString(mapper.createObjectNode().put("model", name).put("input", text));
    JsonNode root;
    try {
      root = mapper.readTree(endpoint.post(headers, body, within));
    } catch (JacksonException e) {
      throw endpoint.failed("answered no JSON", e);
    }
    JsonNode vector = root.path("data").path(0).path("embedding");
    if (!vector.isArray() || vector.isEmpty()) {
      throw endpoint.failed("answered no embedding");
    }
    List<Double> values = new ArrayList<>();
    vector.forEach(value -> values.add(value.asDouble()));
    return values;
  }

  public record Access(Optional<String> key, Duration within) {}
}
