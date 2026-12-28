package dev.hodos.adapter.http;

import dev.hodos.core.port.ModelException;
import java.net.URI;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;

public final class ModelEndpoint {

  public static final int OUTPUT_TOKENS = 4096;

  private static final int SHOWN = 300;
  private static final int STATUS_CLASS = 100;
  private static final int SUCCESS = 2;

  private final Http http;
  private final URI uri;
  private final Optional<String> key;

  public ModelEndpoint(Http http, URI uri, Optional<String> key) {
    this.http = http;
    this.uri = uri;
    this.key = key;
  }

  public String post(Map<String, String> headers, String body, Duration within) {
    HttpAnswer answer;
    try {
      answer = http.post(uri, headers, body, within);
    } catch (HttpFailure e) {
      throw failed("gave no answer: " + e.getMessage(), e);
    }
    if (answer.status() / STATUS_CLASS != SUCCESS) {
      throw failed("answered " + answer.status() + ": " + answer.body());
    }
    return answer.body();
  }

  public ModelException failed(String reason) {
    return new ModelException(message(reason));
  }

  public ModelException failed(String reason, Throwable cause) {
    return new ModelException(message(reason), cause);
  }

  private String message(String reason) {
    String shown = key.map(each -> reason.replace(each, "<key>")).orElse(reason);
    return "the endpoint `" + uri + "` " + shown.substring(0, Math.min(shown.length(), SHOWN));
  }
}
