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
import tools.jackson.databind.json.JsonMapper;

public final class CatalogLayer implements LayerSource {

  private static final String LAYER = "copy";
  private static final String PROPERTIES = ".properties";

  private final SortedMap<String, String> catalogs;
  private final CatalogConcepts concepts;
  private final JsonMapper mapper = new JsonMapper();
  private @Nullable Graph read;

  public CatalogLayer(SortedMap<String, String> catalogs, SortedMap<String, String> concepts) {
    this.catalogs = new TreeMap<>(catalogs);
    this.concepts = new CatalogConcepts(concepts, LAYER);
  }

  @Override
  public Set<NodeKind> kinds() {
    if (catalogs.isEmpty()) {
      return Set.of();
    }
    return concepts.isEmpty()
        ? Set.of(NodeKind.COPY_KEY)
        : Set.of(NodeKind.COPY_KEY, NodeKind.FIELD);
  }

  @Override
  public Graph facts() {
    Graph facts = read;
    if (facts == null) {
      List<Node> nodes = new ArrayList<>();
      List<Diagnostic> diagnostics = new ArrayList<>();
      catalogs.forEach((file, text) -> read(file, text, nodes, diagnostics));
      nodes.addAll(concepts.fields(List.copyOf(nodes)));
      facts = new Graph(nodes, List.of(), diagnostics);
      read = facts;
    }
    return facts;
  }

  @Override
  public Optional<CanonicalId> named(String word) {
    return concepts
        .named(word)
        .filter(id -> facts().nodes().stream().anyMatch(node -> node.id().equals(id)));
  }

  private void read(String file, String text, List<Node> nodes, List<Diagnostic> diagnostics) {
    String locale = locale(file);
    try {
      if (file.endsWith(PROPERTIES)) {
        PropertiesKeys.lines(file, text)
            .forEach((key, line) -> nodes.add(node(file, line, locale, key)));
      } else {
        json(file, text, locale, nodes);
      }
    } catch (JacksonException e) {
      diagnostics.add(problem(e.getOriginalMessage(), file));
    } catch (IllegalArgumentException e) {
      diagnostics.add(problem(String.valueOf(e.getMessage()), file));
    }
  }

  private void json(String file, String text, String locale, List<Node> nodes) {
    try (JsonParser parser = mapper.createParser(text)) {
      if (parser.nextToken() != JsonToken.START_OBJECT) {
        throw new IllegalArgumentException("holds no object of keys");
      }
      keys(parser, "", file, locale, nodes);
    }
  }

  private static void keys(
      JsonParser parser, String prefix, String file, String locale, List<Node> nodes) {
    while (parser.nextToken() == JsonToken.PROPERTY_NAME) {
      String key = prefix + parser.currentName();
      int line = parser.currentTokenLocation().getLineNr();
      if (parser.nextToken() == JsonToken.START_OBJECT) {
        keys(parser, key + ".", file, locale, nodes);
      } else {
        parser.skipChildren();
        nodes.add(node(file, line, locale, key));
      }
    }
  }

  private static Node node(String file, int line, String locale, String key) {
    return new Node(
        CanonicalId.namespaced("", NodeKind.COPY_KEY.label(), locale + "/" + key),
        NodeKind.COPY_KEY,
        LAYER,
        new Span(file, line, line),
        new TreeMap<>(Map.of(Node.LOCALE, locale, Node.KEY, key)));
  }

  private static String locale(String file) {
    String name = file.substring(file.lastIndexOf('/') + 1);
    String base = name.contains(".") ? name.substring(0, name.lastIndexOf('.')) : name;
    return base.contains("_") ? base.substring(base.indexOf('_') + 1) : base;
  }

  private static Diagnostic problem(String subject, String file) {
    return new Diagnostic("parse-error", subject, List.of(new Span(file, 1, 1)));
  }
}
