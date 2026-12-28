package dev.hodos.adapter.openaicompatible;

import dev.hodos.adapter.http.Http;
import dev.hodos.adapter.http.ModelEndpoint;
import dev.hodos.core.config.ModelSettings;
import dev.hodos.core.port.Conversation;
import dev.hodos.core.port.Model;
import dev.hodos.core.port.Turn;
import java.net.URI;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public final class OpenAiCompatibleModel implements Model {

  private final ChatJson json = new ChatJson();
  private final ModelEndpoint endpoint;
  private final String name;
  private final Map<String, String> headers = new TreeMap<>();

  public OpenAiCompatibleModel(Http http, ModelSettings settings, Optional<String> key) {
    endpoint =
        new ModelEndpoint(
            http,
            URI.create(
                settings.endpoint().orElseThrow().toString().replaceFirst("/+$", "")
                    + "/chat/completions"),
            key);
    name = settings.name();
    headers.put("Content-Type", "application/json");
    key.ifPresent(value -> headers.put("Authorization", "Bearer " + value));
  }

  @Override
  public Turn next(Conversation conversation, Duration within) {
    return json.turn(endpoint.post(headers, json.request(name, conversation), within), endpoint);
  }
}
