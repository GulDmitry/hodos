package dev.hodos.adapter.mcp;

import dev.hodos.core.index.Answer;
import io.modelcontextprotocol.common.McpTransportContext;
import io.modelcontextprotocol.json.McpJsonMapper;
import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpStatelessServerFeatures.SyncToolSpecification;
import io.modelcontextprotocol.server.McpStatelessServerHandler;
import io.modelcontextprotocol.spec.McpSchema;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import io.modelcontextprotocol.spec.McpSchema.ErrorCodes;
import io.modelcontextprotocol.spec.McpSchema.JSONRPCMessage;
import io.modelcontextprotocol.spec.McpSchema.JSONRPCRequest;
import io.modelcontextprotocol.spec.McpSchema.JSONRPCResponse;
import io.modelcontextprotocol.spec.McpSchema.JSONRPCResponse.JSONRPCError;
import io.modelcontextprotocol.spec.McpSchema.ServerCapabilities;
import io.modelcontextprotocol.spec.McpSchema.TextContent;
import io.modelcontextprotocol.spec.McpSchema.Tool;
import io.modelcontextprotocol.spec.McpSchema.ToolAnnotations;
import io.modelcontextprotocol.spec.McpStatelessServerTransport;
import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import reactor.core.publisher.Mono;

final class LegacyServer implements McpStatelessServerTransport {

  private final McpJsonMapper mapper;
  private @Nullable McpStatelessServerHandler handler;

  LegacyServer(Catalog catalog, Surface surface, McpJsonMapper mapper) {
    this.mapper = mapper;
    serve(this, catalog, surface, mapper);
  }

  static void serve(
      McpStatelessServerTransport transport,
      Catalog catalog,
      Surface surface,
      McpJsonMapper mapper) {
    McpServer.sync(transport)
        .serverInfo("hodos", surface.version())
        .instructions(surface.instructions())
        .jsonMapper(mapper)
        .capabilities(ServerCapabilities.builder().tools(false).build())
        .tools(
            catalog.definitions().stream()
                .map(definition ->
                    new SyncToolSpecification(
                        tool(definition),
                        (_, request) ->
                            result(
                                catalog
                                    .call(
                                        definition.name(),
                                        Optional.ofNullable(request.arguments()).orElseGet(Map::of))
                                    .orElseThrow())))
                .toList())
        .build();
  }

  @Override
  public void setMcpHandler(McpStatelessServerHandler mcpHandler) {
    handler = mcpHandler;
  }

  @Override
  public Mono<Void> closeGracefully() {
    return Mono.empty();
  }

  Optional<JSONRPCResponse> answered(String line) {
    if (line.isBlank()) {
      return Optional.empty();
    }
    JSONRPCMessage message;
    try {
      message = McpSchema.deserializeJsonRpcMessage(mapper, line);
    } catch (IOException | IllegalArgumentException _) {
      return Optional.of(
          new JSONRPCResponse(
              McpSchema.JSONRPC_VERSION,
              null,
              null,
              new JSONRPCError(ErrorCodes.PARSE_ERROR, "Parse error", null)));
    }
    return message instanceof JSONRPCRequest request
        ? Optional.of(
            Objects.requireNonNull(
                Objects.requireNonNull(handler, "the server sets its handler when built")
                    .handleRequest(McpTransportContext.EMPTY, request)
                    .block(),
                "a request gives a response"))
        : Optional.empty();
  }

  private static CallToolResult result(Answer answer) {
    return CallToolResult.builder()
        .addContent(TextContent.builder(answer.refusal().orElse(answer.text())).build())
        .isError(answer.refusal().isPresent())
        .build();
  }

  private static Tool tool(Definition definition) {
    return Tool.builder(definition.name(), definition.schema())
        .description(definition.description())
        .annotations(new ToolAnnotations(null, true, false, true, false, null))
        .build();
  }
}
