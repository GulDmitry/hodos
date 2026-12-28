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
import java.net.URI;
import java.time.Duration;
import java.time.InstantSource;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class ModelDrivers {

  private static final String CHAT = "openai-compatible";
  private static final String MESSAGES = "anthropic-messages";
  private static final String CLAUDE_CLI = "claude-cli";
  private static final String MODEL = "model";
  private static final String EMBEDDING = "embedding";

  private final Map<String, String> environment;
  private final Http http;
  private final InstantSource clock;
  private final List<String> drivers = List.of(CLAUDE_CLI, MESSAGES, CHAT);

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
    refuse(settings, MODEL, drivers);
    if (CLAUDE_CLI.equals(settings.driver())) {
      return new ClaudeCliModel(settings, lookup(settings), clock);
    }
    refuseSending(settings, MODEL, privateCorpus);
    Optional<String> key = key(settings, MODEL);
    return MESSAGES.equals(settings.driver())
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
          refuse(settings, EMBEDDING, List.of(CHAT));
          refuseAnswers(settings);
          refuseSending(settings, EMBEDDING, navigation.corpus().privateCorpus());
          return new EmbeddingModel(
              http,
              settings,
              new EmbeddingModel.Access(
                  key(settings, EMBEDDING), Duration.ofSeconds(navigation.limits().seconds())));
        });
  }

  private static void refuseAnswers(ModelSettings settings) {
    if (settings.answers().isPresent()) {
      throw new ConfigurationException(
          "the key `embedding.answers` is not one hodos has; only `model` keeps answers");
    }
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
    refuseHostedLocal(settings, under);
    refuseCliKeys(settings, under);
  }

  private static void refuseHostedLocal(ModelSettings settings, String under) {
    boolean hosted = MESSAGES.equals(settings.driver()) || CLAUDE_CLI.equals(settings.driver());
    if (hosted && settings.local()) {
      throw new ConfigurationException(
          "the driver `"
              + settings.driver()
              + "` is hosted, and the key `"
              + under
              + ".local` marks it local");
    }
  }

  private static void refuseCliKeys(ModelSettings settings, String under) {
    boolean cli = CLAUDE_CLI.equals(settings.driver());
    if (!cli && (settings.command().isPresent() || settings.keychain().isPresent())) {
      throw new ConfigurationException(
          "the keys `"
              + under
              + ".command` and `"
              + under
              + ".keychain` belong to the driver `"
              + CLAUDE_CLI
              + "`, and `"
              + under
              + ".driver` names `"
              + settings.driver()
              + "`");
    }
  }

  private static List<String> lookup(ModelSettings settings) {
    return settings
        .keychain()
        .map(item -> List.of("security", "find-generic-password", "-s", item, "-w"))
        .orElse(List.of());
  }

  private static void refuseSending(ModelSettings settings, String under, boolean privateCorpus) {
    URI endpoint =
        settings
            .endpoint()
            .orElseThrow(() ->
                new ConfigurationException(
                    "the key `"
                        + under
                        + ".endpoint` holds no value, and the driver `"
                        + settings.driver()
                        + "` reaches its model over http"));
    if (!settings.local() && !"https".equals(endpoint.getScheme())) {
      throw new ConfigurationException(
          "the key `"
              + under
              + ".endpoint` holds `"
              + endpoint
              + "`, and a model not marked local is reached only over https");
    }
    refusePrivate(settings, under, privateCorpus);
  }

  private static void refusePrivate(ModelSettings settings, String under, boolean privateCorpus) {
    if (privateCorpus && !settings.local()) {
      throw new ConfigurationException(
          "the key `corpus.private` marks the corpus private, and the key `"
              + under
              + ".local` does not mark the model local, nor is it `"
              + CLAUDE_CLI
              + "`");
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
