package dev.hodos.adapter.treesitter;

import dev.hodos.adapter.treesitter.QueryRun.Hit;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.SourceQueries.Capture;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;

final class SpringMappings {

  private static final String REQUEST = "REQUEST";

  private SpringMappings() {}

  static void read(QueryRun run, Constants constants, List<Node> nodes) {
    mappings(
        run, constants, prefixes(run, constants), clients(run, constants), permissions(run), nodes);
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
              _ -> new ArrayList<>())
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
          && key.map(name -> "path".equals(name) || "value".equals(name)).orElse(true)) {
        path = Literals.text(given.get().text(), known);
        unresolved |= path.isEmpty();
      } else if (given.isPresent() && key.filter("method"::equals).isPresent()) {
        verb = given.get().text().replaceAll(".*\\.", "").toUpperCase(Locale.ROOT);
      }
    }
    if (REQUEST.equals(verb)) {
      verb = "ANY";
    }
    Optional<Prefix> prefix = Within.innermost(prefixes, Prefix::span, span);
    Optional<String> head = prefix.flatMap(Prefix::path);
    unresolved |= prefix.isPresent() && head.isEmpty();
    String full = Literals.joined(head.orElse(""), path.orElse(""));
    SortedMap<String, String> fields = new TreeMap<>();
    fields.put(SpringFacts.VERB, verb);
    fields.put(SpringFacts.PATH, full);
    Optional.ofNullable(permissions.get(key(first)))
        .ifPresent(each -> fields.put(SpringFacts.PERMISSION, each));
    if (unresolved) {
      fields.put(SpringFacts.UNRESOLVED, "true");
    }
    return new Node(
        SpringFacts.id(NodeKind.OPERATION, verb + " " + full),
        NodeKind.OPERATION,
        SpringFacts.LAYER,
        span,
        fields);
  }

  private static Node request(Node operation) {
    SortedMap<String, String> fields = new TreeMap<>();
    fields.put("direction", CallFacts.REQUEST);
    String call =
        operation.fields().get(SpringFacts.VERB) + " " + operation.fields().get(SpringFacts.PATH);
    fields.put(SpringFacts.ADDRESS, call);
    if (operation.fields().containsKey(SpringFacts.UNRESOLVED)) {
      fields.put(SpringFacts.UNRESOLVED, "true");
    } else {
      fields.put(CallFacts.REQUEST, call);
    }
    return new Node(
        SpringFacts.id(NodeKind.MESSAGE, call + " (client)"),
        NodeKind.MESSAGE,
        SpringFacts.LAYER,
        operation.span(),
        fields);
  }

  private static String key(Hit hit) {
    Span span = hit.match().first("decl").orElseThrow().span();
    return span.file() + ":" + span.firstLine();
  }

  private record Prefix(Span span, Optional<String> path) {}
}
