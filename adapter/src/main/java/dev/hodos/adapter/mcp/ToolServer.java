package dev.hodos.adapter.mcp;

import io.modelcontextprotocol.common.McpTransportContext;
import io.modelcontextprotocol.json.McpJsonDefaults;
import io.modelcontextprotocol.json.McpJsonMapper;
import io.modelcontextprotocol.modern.JsonRpc;
import io.modelcontextprotocol.modern.JsonRpc.JSONRPCMessage;
import io.modelcontextprotocol.modern.JsonRpc.JSONRPCRequest;
import io.modelcontextprotocol.modern.JsonRpc.JSONRPCResponse;
import io.modelcontextprotocol.modern.JsonRpc.JSONRPCResponse.JSONRPCError;
import io.modelcontextprotocol.modern.McpSchema.ErrorCodes;
import io.modelcontextprotocol.modern.McpSchema.Implementation;
import io.modelcontextprotocol.modern.McpStdio;
import io.modelcontextprotocol.modern.server.McpHeaders;
import io.modelcontextprotocol.modern.server.McpServer;
import io.modelcontextprotocol.modern.server.McpTransportResponse;
import io.modelcontextprotocol.modern.server.feature.ToolsFeature;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class ToolServer {

  private final McpTransportContext context =
      McpTransportContext.create(Map.of(McpHeaders.TRANSPORT_CONTEXT_KEY, McpHeaders.NOT_MIRRORED));
  private final McpJsonMapper mapper = McpJsonDefaults.getMapper();
  private final McpServer server;

  public ToolServer(Asking asking, String version) {
    server =
        McpServer.builder()
            .serverInfo(Implementation.builder("hodos", version).build())
            .jsonMapper(mapper)
            .feature(ToolsFeature.ofSync(new Tools(asking)))
            .build();
  }

  public void serve(Reader in, Writer out) {
    try (BufferedReader reader = new BufferedReader(in)) {
      for (String line = McpStdio.readLine(reader, McpStdio.DEFAULT_INPUT_MAX_SIZE);
          line != null;
          line = McpStdio.readLine(reader, McpStdio.DEFAULT_INPUT_MAX_SIZE)) {
        Optional<JSONRPCMessage> answer = answered(line);
        if (answer.isPresent()) {
          out.write(mapper.writeValueAsString(answer.get()) + "\n");
          out.flush();
        }
      }
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read a message from " + in + " or answer it", e);
    }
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
