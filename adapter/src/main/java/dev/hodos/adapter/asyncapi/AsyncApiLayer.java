package dev.hodos.adapter.asyncapi;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.LayerSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import org.jspecify.annotations.Nullable;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.dataformat.yaml.YAMLMapper;

public final class AsyncApiLayer implements LayerSource {

  private static final String LAYER = "messages";
  private static final String CHANNELS = "channels";
  private static final String ADDRESS = "address";

  private final SortedMap<String, String> contracts;
  private final YAMLMapper mapper = new YAMLMapper();
  private @Nullable Graph read;

  public AsyncApiLayer(SortedMap<String, String> contracts) {
    this.contracts = new TreeMap<>(contracts);
  }

  @Override
  public Set<NodeKind> kinds() {
    return contracts.isEmpty() ? Set.of() : Set.of(NodeKind.MESSAGE);
  }

  @Override
  public Graph facts() {
    Graph facts = read;
    if (facts == null) {
      List<Node> nodes = new ArrayList<>();
      List<Diagnostic> diagnostics = new ArrayList<>();
      contracts.forEach((file, text) -> read(file, text, nodes, diagnostics));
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
      parser.nextToken();
      while (parser.nextToken() == JsonToken.PROPERTY_NAME) {
        boolean channels = CHANNELS.equals(parser.currentName());
        if (parser.nextToken() == JsonToken.START_OBJECT && channels) {
          channels(parser, file, nodes);
        } else {
          parser.skipChildren();
        }
      }
    } catch (JacksonException e) {
      diagnostics.add(
          new Diagnostic("parse-error", e.getOriginalMessage(), List.of(new Span(file, 1, 1))));
    }
  }

  private static void channels(JsonParser parser, String file, List<Node> nodes) {
    while (parser.nextToken() == JsonToken.PROPERTY_NAME) {
      nodes.add(channel(parser, file));
    }
  }

  private static Node channel(JsonParser parser, String file) {
    String address = parser.currentName();
    int first = line(parser);
    int last = first;
    int depth = 0;
    boolean atAddress = false;
    do {
      JsonToken token = parser.nextToken();
      if (atAddress && token == JsonToken.VALUE_STRING) {
        address = parser.getString();
      }
      atAddress =
          depth == 1 && token == JsonToken.PROPERTY_NAME && ADDRESS.equals(parser.currentName());
      if (token.isStructStart()) {
        depth++;
      } else if (token.isStructEnd()) {
        depth--;
      } else {
        last = Math.max(last, token.isScalarValue() ? end(parser) : line(parser));
      }
    } while (depth > 0);
    return new Node(id(address), NodeKind.MESSAGE, LAYER, new Span(file, first, last));
  }

  private static int end(JsonParser parser) {
    int after = parser.currentLocation().getLineNr();
    return parser.currentLocation().getColumnNr() <= 1 ? after - 1 : after;
  }

  private static int line(JsonParser parser) {
    return parser.currentTokenLocation().getLineNr();
  }

  private static CanonicalId id(String address) {
    return CanonicalId.namespaced("", NodeKind.MESSAGE.label(), address);
  }
}
