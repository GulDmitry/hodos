package dev.hodos.adapter.mcp;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.InetAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EraSwitchTest {

  @Test
  void aRequestNamingNoVersionReachesTheLegacyServlet() throws Exception {
    try (HttpEndpoints endpoints =
            new HttpEndpoints(
                Map.of(
                    "specs", new EraSwitch(new FakeServlet("modern"), new FakeServlet("legacy"))),
                new Binding(
                    InetAddress.getLoopbackAddress().getHostAddress(), 0, Optional.empty()));
        HttpClient client = HttpClient.newHttpClient()) {
      URI base = endpoints.start();

      String body =
          client
              .send(
                  HttpRequest.newBuilder(base.resolve("/specs/mcp"))
                      .POST(BodyPublishers.ofString("{}"))
                      .build(),
                  BodyHandlers.ofString())
              .body();

      assertThat(body).isEqualTo("legacy");
    }
  }

  @ParameterizedTest
  @CsvSource({"2026-07-28, modern", "2025-06-18, legacy"})
  void aRequestReachesTheServletOfTheEraItsVersionNames(String version, String reached)
      throws Exception {
    try (HttpEndpoints endpoints =
            new HttpEndpoints(
                Map.of(
                    "specs", new EraSwitch(new FakeServlet("modern"), new FakeServlet("legacy"))),
                new Binding(
                    InetAddress.getLoopbackAddress().getHostAddress(), 0, Optional.empty()));
        HttpClient client = HttpClient.newHttpClient()) {
      URI base = endpoints.start();

      String body =
          client
              .send(
                  HttpRequest.newBuilder(base.resolve("/specs/mcp"))
                      .header("MCP-Protocol-Version", version)
                      .POST(BodyPublishers.ofString("{}"))
                      .build(),
                  BodyHandlers.ofString())
              .body();

      assertThat(body).isEqualTo(reached);
    }
  }
}
