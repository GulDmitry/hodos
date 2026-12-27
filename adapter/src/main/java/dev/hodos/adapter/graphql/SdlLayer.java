package dev.hodos.adapter.graphql;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.layer.FieldFact;
import dev.hodos.core.port.LayerSource;
import graphql.parser.InvalidSyntaxException;
import graphql.parser.Parser;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;

/**
 * The GraphQL schema as one: a query, mutation or subscription field is an operation named by its
 * root type and field, an object, interface or input type an entity, an enum-typed field a field
 * with the enum's values. A schema split across files, with {@code extend}, is read as one.
 */
public final class SdlLayer implements LayerSource {

  public static final String ID = "graphql";

  static final String LAYER = "graphql";

  private final SortedMap<String, String> schemas;
  private @Nullable Graph read;
  private Set<String> tables = Set.of();

  public SdlLayer(SortedMap<String, String> schemas) {
    this.schemas = new TreeMap<>(schemas);
  }

  @Override
  public Set<NodeKind> kinds() {
    return schemas.isEmpty()
        ? Set.of()
        : Set.of(NodeKind.OPERATION, NodeKind.ENTITY, NodeKind.FIELD);
  }

  @Override
  public Graph facts() {
    Graph facts = read;
    if (facts == null) {
      facts = build();
      read = facts;
    }
    return facts;
  }

  @Override
  public Optional<CanonicalId> named(String word) {
    Graph facts = facts();
    CanonicalId operation = id(NodeKind.OPERATION, word);
    return facts.nodes().stream()
        .map(Node::id)
        .filter(operation::equals)
        .findFirst()
        .or(() -> FieldFact.named(LAYER, tables, word));
  }

  private Graph build() {
    List<Diagnostic> diagnostics = new ArrayList<>();
    SortedMap<String, Declared.Parsed> documents = new TreeMap<>();
    schemas.forEach((file, text) -> parse(file, text, documents, diagnostics));
    if (!diagnostics.isEmpty()) {
      return new Graph(List.of(), List.of(), diagnostics);
    }
    Declared declared = new Declared(documents);
    List<Node> nodes = new ArrayList<>();
    List<FieldFact> fields = new ArrayList<>();
    declared.types().forEach(type -> type(declared, type, nodes, fields));
    fields.forEach(field -> nodes.add(field.node()));
    tables = fields.stream().map(FieldFact::table).collect(Collectors.toSet());
    return new Graph(nodes, List.of(), List.of());
  }

  private static void parse(
      String file,
      String text,
      SortedMap<String, Declared.Parsed> documents,
      List<Diagnostic> diagnostics) {
    try {
      documents.put(
          file, new Declared.Parsed(new Parser().parseDocument(text), text.lines().toList()));
    } catch (InvalidSyntaxException e) {
      int line = e.getLocation() == null ? 1 : e.getLocation().getLine();
      diagnostics.add(
          new Diagnostic(
              "parse-error", String.valueOf(e.getMessage()), List.of(new Span(file, line, line))));
    }
  }

  private void type(
      Declared declared, Declared.Type type, List<Node> nodes, List<FieldFact> fields) {
    if (declared.root(type.name())) {
      type.members()
          .forEach(member ->
              nodes.add(
                  new Node(
                      id(NodeKind.OPERATION, type.name() + "." + member.name()),
                      NodeKind.OPERATION,
                      LAYER,
                      member.span())));
      return;
    }
    nodes.add(new Node(id(NodeKind.ENTITY, type.name()), NodeKind.ENTITY, LAYER, type.span()));
    type.members().forEach(member -> fields.add(declared.field(type.name(), member)));
  }

  private static CanonicalId id(NodeKind kind, String name) {
    return CanonicalId.namespaced("", kind.label(), name);
  }
}
