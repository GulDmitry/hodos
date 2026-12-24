package dev.hodos.adapter.openapi;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.LayerSource;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.parser.OpenAPIV3Parser;
import io.swagger.v3.parser.core.models.ParseOptions;
import io.swagger.v3.parser.core.models.SwaggerParseResult;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.regex.Pattern;

public final class OpenApiLayer implements LayerSource {

  private static final String LAYER = "api";
  private static final String NAMED = "#/components/pathItems/";
  private static final Pattern OPERATION =
      Pattern.compile("(GET|PUT|POST|DELETE|OPTIONS|HEAD|PATCH|TRACE) /\\S*");

  private final SortedMap<String, String> descriptions;

  public OpenApiLayer(SortedMap<String, String> descriptions) {
    this.descriptions = new TreeMap<>(descriptions);
  }

  @Override
  public Set<NodeKind> kinds() {
    return descriptions.isEmpty() ? Set.of() : Set.of(NodeKind.OPERATION);
  }

  @Override
  public Graph facts() {
    List<Node> nodes = new ArrayList<>();
    List<Diagnostic> diagnostics = new ArrayList<>();
    descriptions.forEach((file, text) -> read(file, text, nodes, diagnostics));
    return new Graph(nodes, List.of(), diagnostics);
  }

  @Override
  public Optional<CanonicalId> named(String word) {
    return OPERATION.matcher(word).matches() ? Optional.of(id(word)) : Optional.empty();
  }

  private static void read(
      String file, String text, List<Node> nodes, List<Diagnostic> diagnostics) {
    SwaggerParseResult result = new OpenAPIV3Parser().readContents(text, null, options());
    OpenAPI read = result.getOpenAPI();
    if (read == null) {
      diagnostics.add(
          new Diagnostic(
              "parse-error",
              String.join("; ", Optional.ofNullable(result.getMessages()).orElse(List.of())),
              List.of(new Span(file, 1, 1))));
      return;
    }
    Map<String, Span> spans = new OperationSpans().of(file, text);
    Map<String, PathItem> named =
        Optional.ofNullable(read.getComponents()).map(Components::getPathItems).orElseGet(Map::of);
    Optional.ofNullable(read.getPaths())
        .orElseGet(Paths::new)
        .forEach((path, item) -> {
          Span reference = spans.getOrDefault("$REF " + path, new Span(file, 1, 1));
          resolved(item, named).readOperationsMap().keySet().stream()
              .map(method -> method.name().toUpperCase(Locale.ROOT) + " " + path)
              .map(title ->
                  new Node(
                      id(title), NodeKind.OPERATION, LAYER, spans.getOrDefault(title, reference)))
              .forEach(nodes::add);
        });
  }

  private static PathItem resolved(PathItem item, Map<String, PathItem> named) {
    String reference = item.get$ref();
    return reference != null && reference.startsWith(NAMED)
        ? named.getOrDefault(reference.substring(NAMED.length()), item)
        : item;
  }

  private static ParseOptions options() {
    ParseOptions options = new ParseOptions();
    options.setResolve(false);
    return options;
  }

  private static CanonicalId id(String title) {
    return CanonicalId.namespaced("", NodeKind.OPERATION.label(), title);
  }
}
