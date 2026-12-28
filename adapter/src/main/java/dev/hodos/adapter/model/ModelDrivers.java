package dev.hodos.adapter.model;

import dev.hodos.adapter.anthropic.MessagesModel;
import dev.hodos.adapter.claudecli.ClaudeCliModel;
import dev.hodos.adapter.http.Http;
import dev.hodos.adapter.openaicompatible.EmbeddingModel;
import dev.hodos.adapter.openaicompatible.OpenAiCompatibleModel;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.ModelSettings;
import dev.hodos.core.config.Navigation;
import dev.hodos.core.nav.KeptModel;
import dev.hodos.core.port.Embedder;
import dev.hodos.core.port.Model;
import java.time.Duration;
import java.time.InstantSource;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class ModelDrivers {

  private static final String CHAT = "openai-compatible";
  private static final String MODEL = "model";
  private static final String EMBEDDING = "embedding";

  private final Map<String, String> environment;
  private final Http http;
  private final InstantSource clock;
  private final List<String> drivers =
      List.of(ModelRefusals.CLAUDE_CLI, ModelRefusals.MESSAGES, CHAT);

  public ModelDrivers(Map<String, String> environment, Http http, InstantSource clock) {
    this.environment = Map.copyOf(environment);
    this.http = http;
    this.clock = clock;
  }

  public Optional<Model> model(Navigation navigation) {
    return navigation
        .model()
        .map(settings -> kept(model(settings, navigation.corpus().privateCorpus()), settings));
  }

  private Model model(ModelSettings settings, boolean privateCorpus) {
    ModelRefusals.refuse(settings, MODEL, drivers);
    if (ModelRefusals.CLAUDE_CLI.equals(settings.driver())) {
      return new ClaudeCliModel(settings, lookup(settings), clock);
    }
    ModelRefusals.refuseSending(settings, MODEL, privateCorpus);
    Optional<String> key = key(settings, MODEL);
    return ModelRefusals.MESSAGES.equals(settings.driver())
        ? new MessagesModel(http, settings, key.orElseThrow())
        : new OpenAiCompatibleModel(http, settings, key);
  }

  private static Model kept(Model model, ModelSettings settings) {
    return settings
        .answers()
        .<Model>map(folder -> new KeptModel(model, new AnswerFolder(folder), settings.name()))
        .orElse(model);
  }

  public Optional<Embedder> embedder(Navigation navigation) {
    return navigation
        .embedding()
        .map(settings -> {
          ModelRefusals.refuse(settings, EMBEDDING, List.of(CHAT));
          ModelRefusals.refuseAnswers(settings);
          ModelRefusals.refuseSending(settings, EMBEDDING, navigation.corpus().privateCorpus());
          return new EmbeddingModel(
              http,
              settings,
              new EmbeddingModel.Access(
                  key(settings, EMBEDDING), Duration.ofSeconds(navigation.limits().seconds())));
        });
  }

  private static List<String> lookup(ModelSettings settings) {
    return settings
        .keychain()
        .map(item -> List.of("security", "find-generic-password", "-s", item, "-w"))
        .orElse(List.of());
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
