package dev.hodos.adapter.mcp;

import jakarta.servlet.Servlet;
import java.net.InetAddress;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

final class TestEndpointsBuilder {

  private final Map<String, Servlet> trees = new TreeMap<>();
  private Optional<String> token = Optional.empty();

  TestEndpointsBuilder tree(String name, Servlet servlet) {
    trees.put(name, servlet);
    return this;
  }

  TestEndpointsBuilder token(String value) {
    token = Optional.of(value);
    return this;
  }

  HttpEndpoints build() {
    return new HttpEndpoints(
        trees, new Binding(InetAddress.getLoopbackAddress().getHostAddress(), 0, token));
  }
}
