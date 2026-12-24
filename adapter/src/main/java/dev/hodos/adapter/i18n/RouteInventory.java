package dev.hodos.adapter.i18n;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.LayerSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import org.jspecify.annotations.Nullable;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.dataformat.yaml.YAMLMapper;

public final class RouteInventory implements LayerSource {

  private static final String LAYER = "ui";
  private static final String ROUTE = "route";

  private final SortedMap<String, String> inventories;
  private final YAMLMapper mapper = new YAMLMapper();
  private @Nullable Graph read;

  public RouteInventory(SortedMap<String, String> inventories) {
    this.inventories = new TreeMap<>(inventories);
  }

  @Override
  public Set<NodeKind> kinds() {
    return inventories.isEmpty() ? Set.of() : Set.of(NodeKind.UI_STATE);
  }

  @Override
  public Graph facts() {
    Graph facts = read;
    if (facts == null) {
      List<Node> nodes = new ArrayList<>();
      List<Diagnostic> diagnostics = new ArrayList<>();
      inventories.forEach((file, text) -> read(file, text, nodes, diagnostics));
      facts = new Graph(nodes, List.of(), diagnostics);
      read = facts;
    }
    return facts;
  }

  @Override
  public Optional<CanonicalId> named(String word) {
    CanonicalId id = id(word);
    return facts().nodes().stream().map(Node::id).filter(id::equals).findFirst();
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
