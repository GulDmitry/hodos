package dev.hodos.adapter.mcp;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;

final class TestPostBuilder {

  private final HttpRequest.Builder request = HttpRequest.newBuilder();

  TestPostBuilder version(String version) {
    request.header("MCP-Protocol-Version", version);
    return this;
  }

  HttpRequest build(URI base) {
    return request.uri(base.resolve("/specs/mcp")).POST(BodyPublishers.ofString("{}")).build();
  }
}
