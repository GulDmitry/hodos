package dev.hodos.adapter.i18n;

import dev.hodos.adapter.yaml.YamlMappers;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.layer.FileFacts;
import dev.hodos.core.port.LayerSource;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.dataformat.yaml.YAMLMapper;

public final class RouteInventory implements LayerSource {

  public static final String ID = "routes";

  private static final String LAYER = "ui";
  private static final String ROUTE = "route";

  private final YAMLMapper mapper = YamlMappers.readingLayerFiles();
  private final FileFacts inventories;

  public RouteInventory(SortedMap<String, String> inventories) {
    this.inventories = new FileFacts(inventories, this::read, _ -> List.of());
  }

  @Override
  public Set<NodeKind> kinds() {
    return inventories.isEmpty() ? Set.of() : Set.of(NodeKind.UI_STATE);
  }

  @Override
  public Graph facts() {
    return inventories.graph();
  }

  @Override
  public Optional<CanonicalId> named(String word) {
    return inventories.held(id(word));
  }

  private void read(String file, String text, List<Node> nodes, List<Diagnostic> diagnostics) {
    try (JsonParser parser = mapper.createParser(text)) {
      if (parser.nextToken() != JsonToken.START_OBJECT) {
        diagnostics.add(problem("holds no mapping of routes to states", file, 1));
        return;
      }
      while (parser.nextToken() == JsonToken.PROPERTY_NAME) {
        String route = parser.currentName();
        if (parser.nextToken() == JsonToken.START_OBJECT) {
          states(parser, file, route, nodes, diagnostics);
        } else {
          diagnostics.add(problem("route `" + route + "` maps no states", file, line(parser)));
          parser.skipChildren();
        }
      }
    } catch (JacksonException e) {
      diagnostics.add(problem(e.getOriginalMessage(), file, 1));
    }
  }

  private static void states(
      JsonParser parser,
      String file,
      String route,
      List<Node> nodes,
      List<Diagnostic> diagnostics) {
    while (parser.nextToken() == JsonToken.PROPERTY_NAME) {
      String state = parser.currentName();
      int line = line(parser);
      if (parser.nextToken() == JsonToken.VALUE_STRING) {
        nodes.add(
            new Node(
                id(state),
                NodeKind.UI_STATE,
                LAYER,
                new Span(file, line, line),
                new TreeMap<>(Map.of(ROUTE, route, Node.KEY, parser.getString()))));
      } else {
        diagnostics.add(
            problem(
                "state `" + state + "` of route `" + route + "` names no copy key", file, line));
        parser.skipChildren();
      }
    }
  }

  private static Diagnostic problem(String subject, String file, int line) {
    return new Diagnostic("parse-error", subject, List.of(new Span(file, line, line)));
  }

  private static int line(JsonParser parser) {
    return parser.currentTokenLocation().getLineNr();
  }

  private static CanonicalId id(String state) {
    return CanonicalId.namespaced("", NodeKind.UI_STATE.label(), state);
  }
}
