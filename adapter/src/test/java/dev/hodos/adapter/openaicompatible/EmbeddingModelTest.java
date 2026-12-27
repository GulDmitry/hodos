package dev.hodos.adapter.openaicompatible;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.adapter.http.FakeHttp;
import dev.hodos.adapter.http.HttpAnswer;
import dev.hodos.core.config.ModelSettings;
import dev.hodos.core.port.ModelException;
import java.net.URI;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class EmbeddingModelTest {

  private final ModelSettings hosted =
      new ModelSettings(
          "openai-compatible",
          Optional.of(URI.create("https://abc.invalid/v1/")),
          "abc-embed",
          false,
          Optional.of("ABC_KEY"),
          Optional.empty(),
          Optional.empty());

  @Test
  void textIsSentToTheConfiguredModelAndItsVectorReturned() {
    FakeHttp http = new FakeHttp(new HttpAnswer(200, "{\"data\":[{\"embedding\":[0.5,-1.0]}]}"));

    assertThat(
            new EmbeddingModel(
                    http,
                    hosted,
                    new EmbeddingModel.Access(Optional.of("sk-abc-42"), Duration.ofSeconds(90)))
                .embed("Links resolve."))
        .containsExactly(0.5, -1.0);
    assertThat(http.sent())
        .extracting(
            FakeHttp.Sent::uri, FakeHttp.Sent::headers, FakeHttp.Sent::body, FakeHttp.Sent::within)
        .containsExactly(
            tuple(
                URI.create("https://abc.invalid/v1/embeddings"),
                Map.of("Content-Type", "application/json", "Authorization", "Bearer sk-abc-42"),
                "{\"model\":\"abc-embed\",\"input\":\"Links resolve.\"}",
                Duration.ofSeconds(90)));
  }

  @ParameterizedTest
  @ValueSource(strings = {"{\"data\":[{\"embedding\":[]}]}", "{\"data\":[]}"})
  void answerHoldingNoVectorFailsAsModelErrorNamingTheEndpoint(String answer) {
    EmbeddingModel model =
        new EmbeddingModel(
            new FakeHttp(new HttpAnswer(200, answer)),
            hosted,
            new EmbeddingModel.Access(Optional.of("sk-abc-42"), Duration.ofSeconds(90)));

    assertThatThrownBy(() -> model.embed("Links resolve."))
        .isInstanceOf(ModelException.class)
        .hasMessage("the endpoint `https://abc.invalid/v1/embeddings` answered no embedding");
  }
}
