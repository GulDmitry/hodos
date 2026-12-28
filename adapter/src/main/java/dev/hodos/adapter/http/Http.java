package dev.hodos.adapter.http;

import java.net.URI;
import java.time.Duration;
import java.util.Map;

@FunctionalInterface
public interface Http {

  HttpAnswer post(URI uri, Map<String, String> headers, String body, Duration within);
}
