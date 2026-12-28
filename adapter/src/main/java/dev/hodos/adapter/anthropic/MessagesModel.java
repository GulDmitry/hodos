package dev.hodos.adapter.anthropic;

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

public final class MessagesModel implements Model {

  private static final String VERSION = "2023-06-01";

  private final MessagesJson json = new MessagesJson();
  private final ModelEndpoint endpoint;
  private final String name;
  private final Map<String, String> headers;

  public MessagesModel(Http http, ModelSettings settings, String key) {
    endpoint =
        new ModelEndpoint(
            http,
            URI.create(
                settings.endpoint().orElseThrow().toString().replaceFirst("/+$", "") + "/messages"),
            Optional.of(key));
    name = settings.name();
    headers =
        Map.of("Content-Type", "application/json", "x-api-key", key, "anthropic-version", VERSION);
  }

  @Override
  public Turn next(Conversation conversation, Duration within) {
    return json.turn(endpoint.post(headers, json.request(name, conversation), within), endpoint);
  }
}
