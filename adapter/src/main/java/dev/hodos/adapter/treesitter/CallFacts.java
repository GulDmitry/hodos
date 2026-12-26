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

  private record Source(String language, String query, String field, boolean bare) {}

  private static final List<Source> SOURCES =
      List.of(
          new Source("java", "spring/clients", REQUEST, false),
          new Source("typescript", "typescript/http-calls", REQUEST, false),
          new Source("php", "php/http-calls", REQUEST, false),
          new Source("java", "spring/templates", PUBLISHES, false),
          new Source("php", "php/messenger-dispatch", PUBLISHES, true),
          new Source("php", "php/messenger-handlers", LISTENS, true));

  private final Set<NodeKind> kinds;
  private final Graph facts;

  public CallFacts(SourceQueries queries, SortedMap<String, String> sources) {
    try (QueryRun run = new QueryRun(queries, sources)) {
      Constants constants = new Constants(run, "java");
      List<Node> nodes = new ArrayList<>();
      for (Source source : SOURCES) {
        for (Hit hit : run.hits(source.language(), source.query())) {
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
    Optional<String> address =
        source.bare()
            ? Optional.of(written)
            : literal(
                written, "java".equals(source.language()) ? constants.of(hit.file()) : Map.of());
    boolean http = REQUEST.equals(source.field());
    Optional<String> text = http ? address.flatMap(path -> request(hit, path)) : address;
    Span span = hit.match().first("decl").orElseThrow().span();
    SortedMap<String, String> fields = new TreeMap<>();
    fields.put("direction", source.field());
    fields.put("address", text.orElse(written));
    text.ifPresentOrElse(
        value -> fields.put(source.field(), value), () -> fields.put("unresolved", "true"));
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

  private static Optional<String> literal(String written, Map<String, String> constants) {
    String trimmed = written.strip();
    if (trimmed.length() >= 2 && trimmed.startsWith("`") && trimmed.endsWith("`")) {
      return Optional.of(trimmed.substring(1, trimmed.length() - 1));
    }
    return Literals.text(trimmed, constants);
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
