package dev.hodos.adapter.mcp;

import io.modelcontextprotocol.modern.McpHttp;
import io.modelcontextprotocol.modern.McpSchema;
import jakarta.servlet.GenericServlet;
import jakarta.servlet.Servlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.Serial;

public final class EraSwitch extends GenericServlet {

  @Serial private static final long serialVersionUID = 1L;

  private final transient Servlet modern;
  private final transient Servlet legacy;

  public EraSwitch(Servlet modern, Servlet legacy) {
    super();
    this.modern = modern;
    this.legacy = legacy;
  }

  @Override
  public void init(ServletConfig config) throws ServletException {
    super.init(config);
    modern.init(config);
    legacy.init(config);
  }

  @Override
  public void service(ServletRequest request, ServletResponse response)
      throws ServletException, IOException {
    String version = ((HttpServletRequest) request).getHeader(McpHttp.Headers.MCP_PROTOCOL_VERSION);
    (McpSchema.LATEST_PROTOCOL_VERSION.equals(version) ? modern : legacy)
        .service(request, response);
  }

  @Override
  public void destroy() {
    modern.destroy();
    legacy.destroy();
  }
}
