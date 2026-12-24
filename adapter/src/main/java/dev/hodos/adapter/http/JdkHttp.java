package dev.hodos.adapter.http;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeUnit;

public final class JdkHttp implements Http {

  private final HttpClient client = HttpClient.newHttpClient();

  @Override
  public HttpAnswer post(URI uri, Map<String, String> headers, String body, Duration within) {
    HttpRequest.Builder request =
        HttpRequest.newBuilder(uri).timeout(within).POST(HttpRequest.BodyPublishers.ofString(body));
    headers.forEach(request::header);
    try {
      HttpResponse<String> response =
          client
              .sendAsync(request.build(), HttpResponse.BodyHandlers.ofString())
              .orTimeout(within.toMillis(), TimeUnit.MILLISECONDS)
              .join();
      return new HttpAnswer(response.statusCode(), response.body());
    } catch (CompletionException e) {
      throw new HttpFailure(
          reason(Objects.requireNonNullElse(e.getCause(), e))
              + ", given "
              + within.toSeconds()
              + " seconds",
          e);
    }
  }

  private static String reason(Throwable cause) {
    return Objects.requireNonNullElse(cause.getMessage(), cause.getClass().getSimpleName());
  }
}
