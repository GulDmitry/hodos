package dev.hodos.adapter.mcp;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpResponse.BodyHandlers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EraSwitchTest {

  @Test
  void aRequestNamingNoVersionReachesTheLegacyServlet() throws Exception {
    try (HttpEndpoints endpoints =
            new TestEndpointsBuilder()
                .tree("specs", new EraSwitch(new FakeServlet("modern"), new FakeServlet("legacy")))
                .build();
        HttpClient client = HttpClient.newHttpClient()) {
      URI base = endpoints.start();

      String body = client.send(new TestPostBuilder().build(base), BodyHandlers.ofString()).body();

      assertThat(body).isEqualTo("legacy");
    }
  }

  @ParameterizedTest
  @CsvSource({"2026-07-28, modern", "2025-06-18, legacy"})
  void aRequestReachesTheServletOfTheEraItsVersionNames(String version, String reached)
      throws Exception {
    try (HttpEndpoints endpoints =
            new TestEndpointsBuilder()
                .tree("specs", new EraSwitch(new FakeServlet("modern"), new FakeServlet("legacy")))
                .build();
        HttpClient client = HttpClient.newHttpClient()) {
      URI base = endpoints.start();

      String body =
          client
              .send(new TestPostBuilder().version(version).build(base), BodyHandlers.ofString())
              .body();

      assertThat(body).isEqualTo(reached);
    }
  }
}
