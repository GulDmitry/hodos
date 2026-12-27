package dev.hodos.adapter.mcp;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.InetAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.Map;
import java.util.Optional;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.CharRange;
import net.jqwik.api.constraints.Size;
import net.jqwik.api.constraints.StringLength;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class HttpEndpointsTest {

  @ParameterizedTest
  @ValueSource(strings = {"Bearer", "Bearer wrong"})
  void aRequestWithoutTheBearerTokenIsRefusedWith401(String authorization) throws Exception {
    try (HttpEndpoints endpoints =
            new TestEndpointsBuilder()
                .tree("specs", new FakeServlet("answered"))
                .token("secret")
                .build();
        HttpClient client = HttpClient.newHttpClient()) {
      URI base = endpoints.start();

      HttpResponse<String> response =
          client.send(
              HttpRequest.newBuilder(base.resolve("/specs/mcp"))
                  .header("Authorization", authorization)
                  .POST(BodyPublishers.ofString("{}"))
                  .build(),
              BodyHandlers.ofString());

      assertThat(response.statusCode()).isEqualTo(401);
      assertThat(response.headers().firstValue("WWW-Authenticate")).contains("Bearer");
      assertThat(response.body()).doesNotContain("answered");
    }
  }

  @Test
  void aRequestFromAnotherOriginIsRefusedWith403() throws Exception {
    try (HttpEndpoints endpoints =
            new TestEndpointsBuilder().tree("specs", new FakeServlet("answered")).build();
        HttpClient client = HttpClient.newHttpClient()) {
      URI base = endpoints.start();

      HttpResponse<String> response =
          client.send(
              HttpRequest.newBuilder(base.resolve("/specs/mcp"))
                  .header("Origin", "http://attacker.example")
                  .POST(BodyPublishers.ofString("{}"))
                  .build(),
              BodyHandlers.ofString());

      assertThat(response.statusCode()).isEqualTo(403);
    }
  }

  @Test
  void aRequestFromTheBoundHostReachesTheServlet() throws Exception {
    try (HttpEndpoints endpoints =
            new TestEndpointsBuilder().tree("specs", new FakeServlet("answered")).build();
        HttpClient client = HttpClient.newHttpClient()) {
      URI base = endpoints.start();

      HttpResponse<String> response =
          client.send(
              HttpRequest.newBuilder(base.resolve("/specs/mcp"))
                  .header("Origin", "http://" + base.getHost() + ":" + base.getPort())
                  .POST(BodyPublishers.ofString("{}"))
                  .build(),
              BodyHandlers.ofString());

      assertThat(response.statusCode()).isEqualTo(200);
      assertThat(response.body()).isEqualTo("answered");
    }
  }

  @Test
  void twoTreesAnswerOnTwoPaths() throws Exception {
    try (HttpEndpoints endpoints =
            new TestEndpointsBuilder()
                .tree("specs", new FakeServlet("specs"))
                .tree("rules", new FakeServlet("rules"))
                .token("secret")
                .build();
        HttpClient client = HttpClient.newHttpClient()) {
      URI base = endpoints.start();

      HttpRequest.Builder post =
          HttpRequest.newBuilder()
              .header("Authorization", "Bearer secret")
              .header("Origin", base.toString())
              .POST(BodyPublishers.ofString("{}"));

      HttpResponse<String> specs =
          client.send(post.uri(base.resolve("/specs/mcp")).build(), BodyHandlers.ofString());
      HttpResponse<String> rules =
          client.send(post.uri(base.resolve("/rules/mcp")).build(), BodyHandlers.ofString());

      assertThat(specs.body()).isEqualTo("specs");
      assertThat(rules.body()).isEqualTo("rules");
    }
  }

  @Property(seed = "97", tries = 40)
  boolean whenRequestBodyOrHeaderIsAnyBytesThenTheServerAnswersAnErrorStatusAndStaysUp(
      @ForAll @CharRange(from = '!', to = '~') @StringLength(min = 1, max = 60) String credential,
      @ForAll @CharRange(from = '!', to = '~') @StringLength(min = 1, max = 60) String origin,
      @ForAll @Size(max = 300) byte[] body)
      throws IOException, InterruptedException {
    try (HttpEndpoints endpoints =
            new HttpEndpoints(
                Map.of("specs", new FakeServlet("answered")),
                new Binding(
                    InetAddress.getLoopbackAddress().getHostAddress(), 0, Optional.of("secret")));
        HttpClient client = HttpClient.newHttpClient()) {
      URI mcp = endpoints.start().resolve("/specs/mcp");
      int unauthorised =
          client
              .send(
                  HttpRequest.newBuilder(mcp)
                      .header("Authorization", "Bearer x" + credential)
                      .POST(BodyPublishers.ofByteArray(body))
                      .build(),
                  BodyHandlers.ofString())
              .statusCode();
      int foreign =
          client
              .send(
                  HttpRequest.newBuilder(mcp)
                      .header("Authorization", "Bearer secret")
                      .header("Origin", "http://x" + origin)
                      .POST(BodyPublishers.ofByteArray(body))
                      .build(),
                  BodyHandlers.ofString())
              .statusCode();
      int served =
          client
              .send(
                  HttpRequest.newBuilder(mcp)
                      .header("Authorization", "Bearer secret")
                      .POST(BodyPublishers.ofByteArray(body))
                      .build(),
                  BodyHandlers.ofString())
              .statusCode();
      return unauthorised == 401 && foreign == 403 && served == 200;
    }
  }
}
