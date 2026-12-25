package dev.hodos.adapter.mcp;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.Servlet;
import java.net.URI;
import java.util.EnumSet;
import java.util.Map;
import java.util.TreeMap;
import org.eclipse.jetty.ee11.servlet.FilterHolder;
import org.eclipse.jetty.ee11.servlet.ServletContextHandler;
import org.eclipse.jetty.ee11.servlet.ServletHolder;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;

public final class HttpEndpoints implements AutoCloseable {

  private final Server server = new Server();
  private final ServerConnector connector = new ServerConnector(server);

  HttpEndpoints(Map<String, Servlet> trees, Binding binding) {
    connector.setHost(binding.host());
    connector.setPort(binding.port());
    server.addConnector(connector);
    ServletContextHandler context = new ServletContextHandler();
    context.addFilter(
        new FilterHolder(new OriginFilter(binding.host())),
        "/*",
        EnumSet.of(DispatcherType.REQUEST));
    binding
        .token()
        .ifPresent(token ->
            context.addFilter(
                new FilterHolder(new BearerFilter(token)),
                "/*",
                EnumSet.of(DispatcherType.REQUEST)));
    trees.forEach((name, servlet) -> {
      ServletHolder holder = new ServletHolder(name, servlet);
      holder.setAsyncSupported(true);
      context.addServlet(holder, "/" + name + "/mcp");
    });
    server.setHandler(context);
  }

  public static HttpEndpoints serving(Map<String, ToolServer> trees, Binding binding) {
    Map<String, Servlet> servlets = new TreeMap<>();
    trees.forEach((name, tree) -> servlets.put(name, tree.servlet()));
    return new HttpEndpoints(servlets, binding);
  }

  // Jetty's LifeCycle.start and stop declare Exception.
  @SuppressWarnings("PMD.AvoidCatchingGenericException")
  public URI start() {
    try {
      server.start();
    } catch (Exception e) {
      throw new IllegalStateException("Cannot listen on " + connector.getHost(), e);
    }
    return URI.create("http://" + connector.getHost() + ":" + connector.getLocalPort() + "/");
  }

  // Jetty's LifeCycle.start and stop declare Exception.
  @SuppressWarnings("PMD.AvoidCatchingGenericException")
  @Override
  public void close() {
    try {
      server.stop();
    } catch (Exception e) {
      throw new IllegalStateException("Cannot stop listening on " + connector.getHost(), e);
    }
  }
}
