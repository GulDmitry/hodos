package dev.hodos.adapter.model;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.ModelSettings;
import java.net.URI;
import java.util.List;

final class ModelRefusals {

  static final String MESSAGES = "anthropic-messages";
  static final String CLAUDE_CLI = "claude-cli";

  private ModelRefusals() {}

  static void refuseAnswers(ModelSettings settings) {
    if (settings.answers().isPresent()) {
      throw new ConfigurationException(
          "the key `embedding.answers` is not one hodos has; only `model` keeps answers");
    }
  }

  static void refuse(ModelSettings settings, String under, List<String> known) {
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

  static void refuseSending(ModelSettings settings, String under, boolean privateCorpus) {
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
}
