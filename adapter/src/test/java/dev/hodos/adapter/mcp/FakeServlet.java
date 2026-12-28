package dev.hodos.adapter.mcp;

import jakarta.servlet.GenericServlet;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import java.io.IOException;
import java.io.Serial;

final class FakeServlet extends GenericServlet {

  @Serial private static final long serialVersionUID = 1L;

  private final String answer;

  FakeServlet(String answer) {
    super();
    this.answer = answer;
  }

  @Override
  public void service(ServletRequest request, ServletResponse response) throws IOException {
    response.getWriter().write(answer);
  }
}
