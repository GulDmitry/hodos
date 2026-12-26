package dev.hodos.adapter.treesitter;

import dev.hodos.adapter.treesitter.QueryRun.Hit;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.LayerSource;
import dev.hodos.core.port.SourceQueries;
import dev.hodos.core.port.SourceQueries.Capture;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;

public final class SpringFacts implements LayerSource {

  public static final String LAYER = "spring";
  public static final String VERB = "verb";
  public static final String PATH = "path";
  public static final String PERMISSION = "permission";
  public static final String UNRESOLVED = "unresolved";
  public static final String ADDRESS = "address";

  private record Prefix(Span span, Optional<String> path) {}

  private final Set<NodeKind> kinds;
  private final Graph facts;

  public SpringFacts(SourceQueries queries, SortedMap<String, String> sources) {
    try (QueryRun run = new QueryRun(queries, sources)) {
      Constants constants = new Constants(run, "java");
      List<Node> nodes = new ArrayList<>();
      List<Prefix> prefixes = prefixes(run, constants);
      List<Prefix> clients = clients(run, constants);
      Map<String, String> permissions = permissions(run);
      mappings(run, constants, prefixes, clients, permissions, nodes);
      messages(run, constants, nodes);
      kinds = nodes.isEmpty() ? Set.of() : Set.of(NodeKind.OPERATION, NodeKind.MESSAGE);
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
    CanonicalId operation = id(NodeKind.OPERATION, word);
    return facts.nodes().stream().map(Node::id).filter(operation::equals).findFirst();
  }

  private static List<Prefix> prefixes(QueryRun run, Constants constants) {
    return run.hits("java", "spring/class-mappings").stream()
        .map(hit ->
            new Prefix(
                hit.match().first("decl").orElseThrow().span(),
                Literals.text(
                    hit.match().first("path").orElseThrow().text(), constants.of(hit.file()))))
        .toList();
  }

  private static List<Prefix> clients(QueryRun run, Constants constants) {
    return run.hits("java", "spring/feign").stream()
        .map(hit ->
            new Prefix(
                hit.match().first("decl").orElseThrow().span(),
                hit.match()
                    .first("path")
                    .map(path -> Literals.text(path.text(), constants.of(hit.file())))
                    .orElse(Optional.of(""))))
        .sorted(Comparator.comparing(prefix -> prefix.path().filter(String::isEmpty).isPresent()))
        .toList();
  }

  private static Map<String, String> permissions(QueryRun run) {
    Map<String, String> permissions = new LinkedHashMap<>();
    for (Hit hit : run.hits("java", "spring/security")) {
      String expression = hit.match().first("expression").orElseThrow().text();
      permissions.put(key(hit), expression.substring(1, expression.length() - 1));
    }
    return permissions;
  }

  private static void mappings(
      QueryRun run,
      Constants constants,
      List<Prefix> prefixes,
      List<Prefix> clients,
      Map<String, String> permissions,
      List<Node> nodes) {
    Map<String, List<Hit>> byMethod = new LinkedHashMap<>();
    for (Hit hit : run.hits("java", "spring/method-mappings")) {
      byMethod
          .computeIfAbsent(
              key(hit) + ":" + hit.match().first("mapping").orElseThrow().text(),
              k -> new ArrayList<>())
          .add(hit);
    }
    byMethod
        .values()
        .forEach(group -> {
          Hit first = group.getFirst();
          Span span = first.match().first("decl").orElseThrow().span();
          Optional<Prefix> client = Within.innermost(clients, Prefix::span, span);
          nodes.add(
              client.isPresent()
                  ? request(operation(group, constants, List.of(client.get()), permissions))
                  : operation(group, constants, prefixes, permissions));
        });
  }

  private static Node operation(
      List<Hit> group,
      Constants constants,
      List<Prefix> prefixes,
      Map<String, String> permissions) {
    Hit first = group.getFirst();
    Map<String, String> known = constants.of(first.file());
    Span span = first.match().first("decl").orElseThrow().span();
    String mapping = first.match().first("mapping").orElseThrow().text();
    String verb = mapping.replace("Mapping", "").toUpperCase(Locale.ROOT);
    Optional<String> path = Optional.of("");
    boolean unresolved = false;
    for (Hit hit : group) {
      Optional<Capture> given = hit.match().first("path");
      Optional<String> key = hit.match().first("key").map(Capture::text);
      if (given.isPresent()
          && key.map(name -> name.equals("path") || name.equals("value")).orElse(true)) {
        path = Literals.text(given.get().text(), known);
        unresolved |= path.isEmpty();
      } else if (given.isPresent() && key.filter("method"::equals).isPresent()) {
        verb = given.get().text().replaceAll(".*\\.", "").toUpperCase(Locale.ROOT);
      }
    }
    if (verb.equals("REQUEST")) {
      verb = "ANY";
    }
    Optional<Prefix> prefix = Within.innermost(prefixes, Prefix::span, span);
    Optional<String> head = prefix.flatMap(Prefix::path);
    unresolved |= prefix.isPresent() && head.isEmpty();
    String full = Literals.joined(head.orElse(""), path.orElse(""));
    SortedMap<String, String> fields = new TreeMap<>();
    fields.put(VERB, verb);
    fields.put(PATH, full);
    Optional.ofNullable(permissions.get(key(first)))
        .ifPresent(each -> fields.put(PERMISSION, each));
    if (unresolved) {
      fields.put(UNRESOLVED, "true");
    }
    return new Node(
        id(NodeKind.OPERATION, verb + " " + full), NodeKind.OPERATION, LAYER, span, fields);
  }

  private static Node request(Node operation) {
    SortedMap<String, String> fields = new TreeMap<>();
    fields.put("direction", CallFacts.REQUEST);
    String call = operation.fields().get(VERB) + " " + operation.fields().get(PATH);
    fields.put(ADDRESS, call);
    if (operation.fields().containsKey(UNRESOLVED)) {
      fields.put(UNRESOLVED, "true");
    } else {
      fields.put(CallFacts.REQUEST, call);
    }
    return new Node(
        id(NodeKind.MESSAGE, call + " (client)"),
        NodeKind.MESSAGE,
        LAYER,
        operation.span(),
        fields);
  }

  private static void messages(QueryRun run, Constants constants, List<Node> nodes) {
    for (Hit hit : run.hits("java", "spring/listeners")) {
      Capture address = hit.match().first("address").orElseThrow();
      boolean listener = hit.match().first("listener").isPresent();
      Optional<String> name = Literals.text(address.text(), constants.of(hit.file()));
      SortedMap<String, String> fields = new TreeMap<>();
      fields.put("direction", listener ? "consume" : "emit");
      name.ifPresentOrElse(
          text -> {
            fields.put(ADDRESS, text);
            fields.put(listener ? CallFacts.LISTENS : CallFacts.PUBLISHES, text);
          },
          () -> fields.put(UNRESOLVED, "true"));
      nodes.add(
          new Node(
              id(NodeKind.MESSAGE, name.orElse(address.text()) + (listener ? "" : " (send)")),
              NodeKind.MESSAGE,
              LAYER,
              hit.match().first("decl").orElseThrow().span(),
              fields));
    }
  }

  private static String key(Hit hit) {
    Span span = hit.match().first("decl").orElseThrow().span();
    return span.file() + ":" + span.firstLine();
  }

  private static CanonicalId id(NodeKind kind, String word) {
    return CanonicalId.namespaced("", kind.label(), LAYER + ":" + word);
  }
}
