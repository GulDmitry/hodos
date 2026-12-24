package dev.hodos.adapter.model;

import dev.hodos.adapter.anthropic.MessagesModel;
import dev.hodos.adapter.http.Http;
import dev.hodos.adapter.openaicompatible.OpenAiCompatibleModel;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.ModelSettings;
import dev.hodos.core.config.Navigation;
import dev.hodos.core.port.Model;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class ModelDrivers {

  private static final String CHAT = "openai-compatible";
  private static final String MESSAGES = "anthropic-messages";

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
    refuse(settings);
    refuseSending(settings, privateCorpus);
    Optional<String> key = key(settings);
    return MESSAGES.equals(settings.driver())
        ? new MessagesModel(http, settings, key.orElseThrow())
        : new OpenAiCompatibleModel(http, settings, key);
  }

  private void refuse(ModelSettings settings) {
    if (!drivers.contains(settings.driver())) {
      throw new ConfigurationException(
          "key `model.driver` names `"
              + settings.driver()
              + "`, not one hodos has; it has: "
              + String.join(", ", drivers));
    }
    if (MESSAGES.equals(settings.driver()) && settings.local()) {
      throw new ConfigurationException(
          "the driver `" + MESSAGES + "` is hosted, and the key `model.local` marks it local");
    }
  }

  private static void refuseSending(ModelSettings settings, boolean privateCorpus) {
    if (!settings.local() && !"https".equals(settings.endpoint().getScheme())) {
      throw new ConfigurationException(
          "the key `model.endpoint` holds `"
              + settings.endpoint()
              + "`, and a model not marked local is reached only over https");
    }
    if (privateCorpus && !settings.local()) {
      throw new ConfigurationException(
          "the key `corpus.private` marks the corpus private, and the key `model.local` does not"
              + " mark the model local");
    }
  }

  private Optional<String> key(ModelSettings settings) {
    if (settings.keyVariable().isEmpty() && !settings.local()) {
      throw new ConfigurationException(
          "the key `model.key-variable` names no variable, and a model not marked local needs one");
    }
    return settings
        .keyVariable()
        .map(variable ->
            Optional.ofNullable(environment.get(variable))
                .filter(value -> !value.isBlank())
                .orElseThrow(() ->
                    new ConfigurationException(
                        "the key `model.key-variable` names `"
                            + variable
                            + "`, which the environment does not set")));
  }
}
