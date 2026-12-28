package dev.hodos.adapter.mcp;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URI;
import java.util.Objects;

final class OriginFilter implements Filter {

  private final String host;

  OriginFilter(String host) {
    this.host = host;
  }

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    String origin = ((HttpServletRequest) request).getHeader("Origin");
    if (origin == null || host.equals(hostOf(origin))) {
      chain.doFilter(request, response);
    } else {
      ((HttpServletResponse) response).sendError(HttpServletResponse.SC_FORBIDDEN);
    }
  }

  private static String hostOf(String origin) {
    try {
      return Objects.requireNonNullElse(URI.create(origin).getHost(), "");
    } catch (IllegalArgumentException _) {
      return "";
    }
  }
}
