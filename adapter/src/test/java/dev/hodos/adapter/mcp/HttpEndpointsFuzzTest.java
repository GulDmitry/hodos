package dev.hodos.adapter.mcp;

import java.net.InetAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.Map;
import java.util.Optional;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.CharRange;
import net.jqwik.api.constraints.Size;
import net.jqwik.api.constraints.StringLength;

class HttpEndpointsFuzzTest {

  @Property(seed = "97", tries = 40)
  boolean whenRequestBodyOrHeaderIsAnyBytesThenTheServerAnswersAnErrorStatusAndStaysUp(
      @ForAll @CharRange(from = '!', to = '~') @StringLength(min = 1, max = 60) String credential,
      @ForAll @CharRange(from = '!', to = '~') @StringLength(min = 1, max = 60) String origin,
      @ForAll @Size(max = 300) byte[] body)
      throws Exception {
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
