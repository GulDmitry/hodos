package dev.hodos.adapter.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.adapter.http.FakeHttp;
import dev.hodos.adapter.http.Http;
import dev.hodos.adapter.http.HttpAnswer;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.ModelSettings;
import dev.hodos.core.config.NavLimits;
import dev.hodos.core.config.Navigation;
import dev.hodos.core.nav.Conversation;
import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ModelDriversTest {

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "openai-compatible | https://abc.invalid/v1/chat/completions | {\"choices\":[{\"message\":{}}]}"
            + " | Authorization | Bearer sk-abc-42",
        "anthropic-messages | https://abc.invalid/v1/messages | {\"content\":[]} | x-api-key"
            + " | sk-abc-42"
      })
  void driverTheConfigurationNamesCallsItsEndpointAndNoOtherWithTheKeyOfItsVariable(
      String driver, URI called, String answer, String header, String key) {
    List<URI> sent = new ArrayList<>();
    List<Map<String, String>> headers = new ArrayList<>();
    Http http =
        (uri, given, _, _) -> {
          sent.add(uri);
          headers.add(given);
          return new HttpAnswer(200, answer);
        };

    new ModelDrivers(Map.of("ABC_KEY", "sk-abc-42"), http)
        .model(
            new Navigation(
                new NavLimits(12, 40_000, 600),
                Optional.of(
                    new ModelSettings(
                        driver,
                        URI.create("https://abc.invalid/v1"),
                        "abc-small",
                        false,
                        Optional.of("ABC_KEY"))),
                Optional.empty(),
                false))
        .orElseThrow()
        .next(new Conversation("Find.", List.of(), List.of()), Duration.ofSeconds(500));

    assertThat(sent).containsExactly(called);
    assertThat(headers).extracting(each -> each.get(header)).containsExactly(key);
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "chat-two | false | https | ABC_KEY | false | key `model.driver` names `chat-two`, not"
            + " one hodos has; it has: anthropic-messages, openai-compatible",
        "anthropic-messages | true | https | ABC_KEY | false | the driver `anthropic-messages` is"
            + " hosted, and the key `model.local` marks it local",
        "anthropic-messages | false | https | ABC_KEY | true | the key `corpus.private` marks the"
            + " corpus private, and the key `model.local` does not mark the model local",
        "openai-compatible | false | http | ABC_KEY | false | the key `model.endpoint` holds"
            + " `http://abc.invalid/v1`, and a model not marked local is reached only over https",
        "openai-compatible | false | https | ABC_UNSET | false | the key `model.key-variable`"
            + " names `ABC_UNSET`, which the environment does not set",
        "openai-compatible | false | https | ABC_BLANK | false | the key `model.key-variable`"
            + " names `ABC_BLANK`, which the environment does not set",
        "openai-compatible | false | https | '' | false | the key `model.key-variable` names no"
            + " variable, and a model not marked local needs one"
      })
  void configurationNamingNoModelHodosCanCallSafelyIsRefusedNamingTheKeysAndCallsNoModel(
      String driver,
      boolean local,
      String scheme,
      String variable,
      boolean privateCorpus,
      String reason) {
    List<URI> sent = new ArrayList<>();
    Http http =
        (uri, _, _, _) -> {
          sent.add(uri);
          return new HttpAnswer(200, "{}");
        };
    ModelDrivers drivers = new ModelDrivers(Map.of("ABC_KEY", "sk-abc-42", "ABC_BLANK", " "), http);
    Navigation navigation =
        new Navigation(
            new NavLimits(12, 40_000, 600),
            Optional.of(
                new ModelSettings(
                    driver,
                    URI.create(scheme + "://abc.invalid/v1"),
                    "abc-small",
                    local,
                    Optional.of(variable).filter(name -> !name.isEmpty()))),
            Optional.empty(),
            privateCorpus);

    assertThatThrownBy(() -> drivers.model(navigation))
        .isInstanceOf(ConfigurationException.class)
        .hasMessage(reason);
    assertThat(sent).isEmpty();
  }

  @Test
  void localModelNamingNoKeyVariableIsCalledWithoutKey() {
    List<Map<String, String>> sent = new ArrayList<>();
    Http http =
        (_, headers, _, _) -> {
          sent.add(headers);
          return new HttpAnswer(200, "{\"choices\":[{\"message\":{}}]}");
        };

    new ModelDrivers(Map.of(), http)
        .model(
            new Navigation(
                new NavLimits(12, 40_000, 600),
                Optional.of(
                    new ModelSettings(
                        "openai-compatible",
                        URI.create("http://localhost:11434/v1"),
                        "qwen3:8b",
                        true,
                        Optional.empty())),
                Optional.empty(),
                true))
        .orElseThrow()
        .next(new Conversation("Find.", List.of(), List.of()), Duration.ofSeconds(500));

    assertThat(sent).containsExactly(Map.of("Content-Type", "application/json"));
  }

  @Test
  void embeddingNamingDriverWithNoEmbeddingsIsRefusedNamingItsKey() {
    ModelDrivers drivers =
        new ModelDrivers(Map.of("ABC_KEY", "sk-abc-42"), new FakeHttp(new HttpAnswer(200, "{}")));
    Navigation navigation =
        new Navigation(
            new NavLimits(12, 40_000, 600),
            Optional.empty(),
            Optional.of(
                new ModelSettings(
                    "anthropic-messages",
                    URI.create("https://abc.invalid/v1"),
                    "abc-embed",
                    false,
                    Optional.of("ABC_KEY"))),
            false);

    assertThatThrownBy(() -> drivers.embedder(navigation))
        .isInstanceOf(ConfigurationException.class)
        .hasMessage(
            "key `embedding.driver` names `anthropic-messages`, not one hodos has; it has:"
                + " openai-compatible");
  }

  @Test
  void embeddingOfPrivateCorpusOnHostedModelIsRefusedNamingItsKey() {
    ModelDrivers drivers =
        new ModelDrivers(Map.of("ABC_KEY", "sk-abc-42"), new FakeHttp(new HttpAnswer(200, "{}")));
    Navigation navigation =
        new Navigation(
            new NavLimits(12, 40_000, 600),
            Optional.empty(),
            Optional.of(
                new ModelSettings(
                    "openai-compatible",
                    URI.create("https://abc.invalid/v1"),
                    "abc-embed",
                    false,
                    Optional.of("ABC_KEY"))),
            true);

    assertThatThrownBy(() -> drivers.embedder(navigation))
        .isInstanceOf(ConfigurationException.class)
        .hasMessage(
            "the key `corpus.private` marks the corpus private, and the key `embedding.local` does"
                + " not mark the model local");
  }
}
