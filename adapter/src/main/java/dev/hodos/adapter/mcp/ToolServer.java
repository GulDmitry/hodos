package dev.hodos.adapter.mcp;

import io.modelcontextprotocol.common.McpTransportContext;
import io.modelcontextprotocol.json.McpJsonDefaults;
import io.modelcontextprotocol.json.McpJsonMapper;
import io.modelcontextprotocol.modern.JsonRpc;
import io.modelcontextprotocol.modern.JsonRpc.JSONRPCMessage;
import io.modelcontextprotocol.modern.JsonRpc.JSONRPCRequest;
import io.modelcontextprotocol.modern.JsonRpc.JSONRPCResponse;
import io.modelcontextprotocol.modern.JsonRpc.JSONRPCResponse.JSONRPCError;
import io.modelcontextprotocol.modern.McpSchema;
import io.modelcontextprotocol.modern.McpSchema.ErrorCodes;
import io.modelcontextprotocol.modern.McpSchema.Implementation;
import io.modelcontextprotocol.modern.McpStdio;
import io.modelcontextprotocol.modern.server.McpHeaders;
import io.modelcontextprotocol.modern.server.McpServer;
import io.modelcontextprotocol.modern.server.McpTransportResponse;
import io.modelcontextprotocol.modern.server.feature.ToolsFeature;
import io.modelcontextprotocol.modern.server.transport.HttpServletMcpTransport;
import io.modelcontextprotocol.server.transport.HttpServletStatelessServerTransport;
import io.modelcontextprotocol.server.transport.ServerHttpHeaderValidator;
import jakarta.servlet.Servlet;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

public final class ToolServer {

  private final McpTransportContext context =
      McpTransportContext.create(Map.of(McpHeaders.TRANSPORT_CONTEXT_KEY, McpHeaders.NOT_MIRRORED));
  private final McpJsonMapper mapper = McpJsonDefaults.getMapper();
  private final McpServer server;
  private final LegacyServer legacy;
  private final Catalog catalog;
  private final Surface surface;

  public ToolServer(Asking asking, Surface surface, Optional<Judging> judging) {
    this.surface = surface;
    catalog = new Catalog(asking, surface, judging);
    server =
        McpServer.builder()
            .serverInfo(Implementation.builder("hodos", surface.version()).build())
            .instructions(surface.instructions())
            .jsonMapper(mapper)
            .feature(ToolsFeature.ofSync(new Tools(catalog)))
            .build();
    legacy = new LegacyServer(catalog, surface, mapper);
  }

  public void serve(Reader in, Writer out) {
    try (BufferedReader reader = new BufferedReader(in)) {
      boolean older = false;
      for (String line = McpStdio.readLine(reader, McpStdio.DEFAULT_INPUT_MAX_SIZE);
          line != null;
          line = McpStdio.readLine(reader, McpStdio.DEFAULT_INPUT_MAX_SIZE)) {
        older = older || initializes(line);
        Optional<?> answer = older ? legacy.answered(line) : answered(line);
        if (answer.isPresent()) {
          out.write(mapper.writeValueAsString(answer.get()) + "\n");
          out.flush();
        }
      }
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read a message from " + in + " or answer it", e);
    }
  }

  Servlet servlet() {
    HttpServletStatelessServerTransport older =
        HttpServletStatelessServerTransport.builder()
            .jsonMapper(mapper)
            .httpHeaderValidator(ServerHttpHeaderValidator.NOOP)
            .build();
    LegacyServer.serve(older, catalog, surface, mapper);
    // Origin is judged by OriginFilter in front, which lets the bound host's own pages through.
    return new EraSwitch(
        HttpServletMcpTransport.builder(server)
            .jsonMapper(mapper)
            .httpHeaderValidator(ServerHttpHeaderValidator.NOOP)
            .build(),
        older);
  }

  private boolean initializes(String line) {
    try {
      return JsonRpc.deserializeMessage(mapper, line) instanceof JSONRPCRequest request
          && io.modelcontextprotocol.spec.McpSchema.METHOD_INITIALIZE.equals(request.method())
          && !claimsModern(request.params());
    } catch (IOException | JsonRpc.InvalidMessageException _) {
      return false;
    }
  }

  private static boolean claimsModern(@Nullable Object params) {
    return params instanceof Map<?, ?> given
        && given.get("_meta") instanceof Map<?, ?> meta
        && meta.get(McpSchema.MetaKeys.PROTOCOL_VERSION) instanceof String;
  }

  private Optional<JSONRPCMessage> answered(String line) {
    if (line.isBlank()) {
      return Optional.empty();
    }
    JSONRPCMessage message;
    try {
      message = JsonRpc.deserializeMessage(mapper, line);
    } catch (IOException _) {
      return Optional.of(
          JSONRPCResponse.error(null, new JSONRPCError(ErrorCodes.PARSE_ERROR, "Parse error")));
    } catch (JsonRpc.InvalidMessageException e) {
      return Optional.of(
          JSONRPCResponse.error(
              e.id(), new JSONRPCError(ErrorCodes.INVALID_REQUEST, "Invalid JSON-RPC message")));
    }
    if (!(message instanceof JSONRPCRequest request)) {
      return Optional.empty();
    }
    McpTransportResponse response =
        Objects.requireNonNull(
            server.handleBlocking(context, request).block(), "a request gives a response");
    // Only subscriptions/listen streams, and this server registers no change publisher.
    return Optional.of(
        response instanceof McpTransportResponse.Result result
            ? result.response()
            : ((McpTransportResponse.Error) response).response());
  }
}
