package dev.hodos.adapter.mcp;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;

final class BearerFilter implements Filter {

  private final byte[] expected;

  BearerFilter(String token) {
    expected = digest("Bearer " + token);
  }

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    String given =
        Objects.requireNonNullElse(((HttpServletRequest) request).getHeader("Authorization"), "");
    // Digests of equal length, so the comparison's time tells nothing of the token.
    if (MessageDigest.isEqual(expected, digest(given))) {
      chain.doFilter(request, response);
    } else {
      HttpServletResponse refused = (HttpServletResponse) response;
      refused.setHeader("WWW-Authenticate", "Bearer");
      refused.sendError(HttpServletResponse.SC_UNAUTHORIZED);
    }
  }

  private static byte[] digest(String text) {
    String algorithm = "SHA-256";
    try {
      return MessageDigest.getInstance(algorithm).digest(text.getBytes(StandardCharsets.UTF_8));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("This JDK lacks " + algorithm, e);
    }
  }
}
