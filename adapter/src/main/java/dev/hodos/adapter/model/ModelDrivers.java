package dev.hodos.adapter.model;

import dev.hodos.adapter.anthropic.MessagesModel;
import dev.hodos.adapter.http.Http;
import dev.hodos.adapter.openaicompatible.EmbeddingModel;
import dev.hodos.adapter.openaicompatible.OpenAiCompatibleModel;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.ModelSettings;
import dev.hodos.core.config.Navigation;
import dev.hodos.core.port.Embedder;
import dev.hodos.core.port.Model;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class ModelDrivers {

  private static final String CHAT = "openai-compatible";
  private static final String MESSAGES = "anthropic-messages";
  private static final String MODEL = "model";
  private static final String EMBEDDING = "embedding";

  private final Map<String, String> environment;
  private final Http http;
  private final List<String> drivers = List.of(MESSAGES, CHAT);

  public ModelDrivers(Map<String, String> environment, Http http) {
    this.environment = Map.copyOf(environment);
    this.http = http;
  }

  public Optional<Model> model(Navigation navigation) {
    return navigation.model().map(settings -> model(settings, navigation.privateCorpus()));
  }

  private Model model(ModelSettings settings, boolean privateCorpus) {
    refuse(settings, MODEL, drivers);
    refuseSending(settings, MODEL, privateCorpus);
    Optional<String> key = key(settings, MODEL);
    return MESSAGES.equals(settings.driver())
        ? new MessagesModel(http, settings, key.orElseThrow())
        : new OpenAiCompatibleModel(http, settings, key);
  }

  public Optional<Embedder> embedder(Navigation navigation) {
    return navigation
        .embedding()
        .map(settings -> {
          refuse(settings, EMBEDDING, List.of(CHAT));
          refuseSending(settings, EMBEDDING, navigation.privateCorpus());
          return new EmbeddingModel(
              http,
              settings,
              new EmbeddingModel.Access(
                  key(settings, EMBEDDING), Duration.ofSeconds(navigation.limits().seconds())));
        });
  }

  private static void refuse(ModelSettings settings, String under, List<String> known) {
    if (!known.contains(settings.driver())) {
      throw new ConfigurationException(
          "key `"
              + under
              + ".driver` names `"
              + settings.driver()
              + "`, not one hodos has; it has: "
              + String.join(", ", known));
    }
    if (MESSAGES.equals(settings.driver()) && settings.local()) {
      throw new ConfigurationException(
          "the driver `"
              + MESSAGES
              + "` is hosted, and the key `"
              + under
              + ".local` marks it local");
    }
  }

  private static void refuseSending(ModelSettings settings, String under, boolean privateCorpus) {
    if (!settings.local() && !"https".equals(settings.endpoint().getScheme())) {
      throw new ConfigurationException(
          "the key `"
              + under
              + ".endpoint` holds `"
              + settings.endpoint()
              + "`, and a model not marked local is reached only over https");
    }
    if (privateCorpus && !settings.local()) {
      throw new ConfigurationException(
          "the key `corpus.private` marks the corpus private, and the key `"
              + under
              + ".local` does not mark the model local");
    }
  }

  private Optional<String> key(ModelSettings settings, String under) {
    if (settings.keyVariable().isEmpty() && !settings.local()) {
      throw new ConfigurationException(
          "the key `"
              + under
              + ".key-variable` names no variable, and a model not marked local needs one");
    }
    return settings
        .keyVariable()
        .map(variable ->
            Optional.ofNullable(environment.get(variable))
                .filter(value -> !value.isBlank())
                .orElseThrow(() ->
                    new ConfigurationException(
                        "the key `"
                            + under
                            + ".key-variable` names `"
                            + variable
                            + "`, which the environment does not set")));
  }
}
