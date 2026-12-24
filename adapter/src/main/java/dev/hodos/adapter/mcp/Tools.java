package dev.hodos.adapter.mcp;

import dev.hodos.core.index.Answer;
import dev.hodos.core.index.Verb;
import io.modelcontextprotocol.modern.McpSchema.CallToolOutcome;
import io.modelcontextprotocol.modern.McpSchema.CallToolRequest;
import io.modelcontextprotocol.modern.McpSchema.CallToolResult;
import io.modelcontextprotocol.modern.McpSchema.TextContent;
import io.modelcontextprotocol.modern.McpSchema.Tool;
import io.modelcontextprotocol.modern.McpSchema.ToolAnnotations;
import io.modelcontextprotocol.modern.server.McpRequestContext;
import io.modelcontextprotocol.modern.server.McpSyncResponse;
import io.modelcontextprotocol.modern.server.feature.McpSyncTool;
import io.modelcontextprotocol.modern.server.feature.McpSyncToolRepository;
import io.modelcontextprotocol.modern.server.feature.ToolsPage;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

final class Tools implements McpSyncToolRepository {

  private static final String CONTINUE = "continue";

  private final Asking asking;

  Tools(Asking asking) {
    this.asking = asking;
  }

  @Override
  public ToolsPage list(McpRequestContext ctx, @Nullable String cursor) {
    return ToolsPage.of(Arrays.stream(Verb.values()).map(Tools::definition).toList());
  }

  @Override
  public @Nullable McpSyncTool find(McpRequestContext ctx, String name) {
    return Arrays.stream(Verb.values())
        .filter(verb -> verb.label().equals(name))
        .findFirst()
        .map(verb -> McpSyncTool.of(definition(verb), (_, request) -> called(verb, request)))
        .orElse(null);
  }

  private McpSyncResponse<CallToolOutcome> called(Verb verb, CallToolRequest request) {
    Map<String, Object> arguments = Optional.ofNullable(request.arguments()).orElseGet(Map::of);
    Answer answer =
        asking.answer(
            verb,
            verb.parameters().stream().map(name -> text(arguments, name)).toList(),
            Optional.of(text(arguments, CONTINUE)).filter(id -> !id.isEmpty()));
    return McpSyncResponse.<CallToolOutcome>result(
        CallToolResult.builder()
            .addContent(TextContent.builder(answer.refusal().orElse(answer.text())).build())
            .isError(answer.refusal().isPresent())
            .build());
  }

  private static String text(Map<String, Object> arguments, String name) {
    return Optional.ofNullable(arguments.get(name)).map(String::valueOf).orElse("");
  }

  private static Tool definition(Verb verb) {
    Map<String, Object> properties = new LinkedHashMap<>();
    verb.parameters().forEach(name -> properties.put(name, Map.of("type", "string")));
    properties.put(
        CONTINUE, Map.of("type", "string", "description", "The continuation id of a cut answer."));
    return Tool.builder(verb.label(), Map.of("type", "object", "properties", properties))
        .description(verb.description())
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
