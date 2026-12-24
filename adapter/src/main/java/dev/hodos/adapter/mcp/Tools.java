package dev.hodos.adapter.mcp;

import dev.hodos.core.index.Answer;
import io.modelcontextprotocol.modern.McpSchema.CallToolOutcome;
import io.modelcontextprotocol.modern.McpSchema.CallToolResult;
import io.modelcontextprotocol.modern.McpSchema.TextContent;
import io.modelcontextprotocol.modern.McpSchema.Tool;
import io.modelcontextprotocol.modern.McpSchema.ToolAnnotations;
import io.modelcontextprotocol.modern.server.McpRequestContext;
import io.modelcontextprotocol.modern.server.McpSyncResponse;
import io.modelcontextprotocol.modern.server.feature.McpSyncTool;
import io.modelcontextprotocol.modern.server.feature.McpSyncToolRepository;
import io.modelcontextprotocol.modern.server.feature.ToolsPage;
import java.util.Map;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

final class Tools implements McpSyncToolRepository {

  private final Catalog catalog;

  Tools(Catalog catalog) {
    this.catalog = catalog;
  }

  @Override
  public ToolsPage list(McpRequestContext ctx, @Nullable String cursor) {
    return ToolsPage.of(catalog.definitions().stream().map(Tools::tool).toList());
  }

  @Override
  public @Nullable McpSyncTool find(McpRequestContext ctx, String name) {
    return catalog.definitions().stream()
        .filter(definition -> definition.name().equals(name))
        .findFirst()
        .map(definition ->
            McpSyncTool.of(
                tool(definition),
                (_, request) ->
                    result(
                        catalog
                            .call(name, Optional.ofNullable(request.arguments()).orElseGet(Map::of))
                            .orElseThrow())))
        .orElse(null);
  }

  private static McpSyncResponse<CallToolOutcome> result(Answer answer) {
    return McpSyncResponse.<CallToolOutcome>result(
        CallToolResult.builder()
            .addContent(TextContent.builder(answer.refusal().orElse(answer.text())).build())
            .isError(answer.refusal().isPresent())
            .build());
  }

  private static Tool tool(Definition definition) {
    return Tool.builder(definition.name(), definition.schema())
        .description(definition.description())
        .annotations(
            ToolAnnotations.builder()
                .readOnlyHint(true)
                .destructiveHint(false)
                .idempotentHint(true)
                .openWorldHint(false)
                .build())
        .build();
  }
}
