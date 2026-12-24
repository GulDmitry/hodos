package dev.hodos.adapter.http;

import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class FakeHttp implements Http {

  private final HttpAnswer answer;
  private final List<Sent> sent = new ArrayList<>();

  public FakeHttp(HttpAnswer answer) {
    this.answer = answer;
  }

  @Override
  public HttpAnswer post(URI uri, Map<String, String> headers, String body, Duration within) {
    sent.add(new Sent(uri, Map.copyOf(headers), body, within));
    return answer;
  }

  public List<Sent> sent() {
    return List.copyOf(sent);
  }

  public record Sent(URI uri, Map<String, String> headers, String body, Duration within) {}
}
