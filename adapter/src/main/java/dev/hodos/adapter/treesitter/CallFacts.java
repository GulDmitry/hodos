package dev.hodos.adapter.treesitter;

import dev.hodos.adapter.treesitter.QueryRun.Hit;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.LayerSource;
import dev.hodos.core.port.SourceQueries;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.regex.Pattern;

public final class CallFacts implements LayerSource {

  public static final String LAYER = "calls";
  public static final String REQUEST = "request";
  public static final String PUBLISHES = "publishes";
  public static final String LISTENS = "listens";

  private static final Pattern HOST = Pattern.compile("^[a-z][a-z0-9+.-]*://[^/]*");
  private static final Pattern SUBSTITUTION = Pattern.compile("\\$\\{[^}]*}|\\{\\$[^}]*}|\\$\\w+");

  private enum Source {
    SPRING_CLIENTS("java", "spring/clients", REQUEST, false),
    TYPESCRIPT_HTTP("typescript", "typescript/http-calls", REQUEST, false),
    PHP_HTTP("php", "php/http-calls", REQUEST, false),
    SPRING_TEMPLATES("java", "spring/templates", PUBLISHES, false),
    PHP_DISPATCH("php", "php/messenger-dispatch", PUBLISHES, true),
    PHP_HANDLERS("php", "php/messenger-handlers", LISTENS, true);

    private final String language;
    private final String query;
    private final String field;
    private final boolean bare;

    Source(String language, String query, String field, boolean bare) {
      this.language = language;
      this.query = query;
      this.field = field;
      this.bare = bare;
    }

    List<Hit> hits(QueryRun run) {
      return run.hits(language, query);
    }

    String field() {
      return field;
    }

    boolean http() {
      return REQUEST.equals(field);
    }

    Optional<String> address(String written, Hit hit, Constants constants) {
      if (bare) {
        return Optional.of(written);
      }
      return literal(written, "java".equals(language) ? constants.of(hit.file()) : Map.of());
    }

    private static Optional<String> literal(String written, Map<String, String> constants) {
      String trimmed = written.strip();
      if (trimmed.length() >= 2 && trimmed.startsWith("`") && trimmed.endsWith("`")) {
        return Optional.of(trimmed.substring(1, trimmed.length() - 1));
      }
      return Literals.text(trimmed, constants);
    }
  }

  private final Set<NodeKind> kinds;
  private final Graph facts;

  public CallFacts(SourceQueries queries, SortedMap<String, String> sources) {
    try (QueryRun run = new QueryRun(queries, sources)) {
      Constants constants = new Constants(run, "java");
      List<Node> nodes = new ArrayList<>();
      for (Source source : Source.values()) {
        for (Hit hit : source.hits(run)) {
          nodes.add(node(source, hit, constants));
        }
      }
      kinds = nodes.isEmpty() ? Set.of() : Set.of(NodeKind.MESSAGE);
      facts = new Graph(nodes, List.of(), run.diagnostics());
    }
  }

  @Override
  public Set<NodeKind> kinds() {
    return kinds;
  }

  @Override
  public Graph facts() {
    return facts;
  }

  @Override
  public Optional<CanonicalId> named(String word) {
    return Optional.empty();
  }

  private static Node node(Source source, Hit hit, Constants constants) {
    String written = hit.match().first("address").orElseThrow().text();
    Optional<String> address = source.address(written, hit, constants);
    Optional<String> text = source.http() ? address.flatMap(path -> request(hit, path)) : address;
    SortedMap<String, String> fields = new TreeMap<>();
    fields.put("direction", source.field());
    fields.put("address", text.orElse(written));
    text.ifPresentOrElse(
        value -> fields.put(source.field(), value), () -> fields.put("unresolved", "true"));
    Span span = hit.match().first("decl").orElseThrow().span();
    return new Node(
        CanonicalId.namespaced(
            "",
            NodeKind.MESSAGE.label(),
            LAYER
                + ":"
                + source.field()
                + " "
                + text.orElse(written)
                + " in "
                + span.file()
                + ":"
                + span.firstLine()),
        NodeKind.MESSAGE,
        LAYER,
        span,
        fields);
  }

  private static Optional<String> request(Hit hit, String address) {
    String verb = hit.match().first("verb").orElseThrow().text();
    String path =
        SUBSTITUTION.matcher(HOST.matcher(address.strip()).replaceFirst("")).replaceAll("{}");
    return path.startsWith("/")
        ? Optional.of(
            Literals.text(verb, Map.of()).orElse(verb).toUpperCase(Locale.ROOT) + " " + path)
        : Optional.empty();
  }
}
