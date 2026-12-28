package dev.hodos.adapter.graphql;

import dev.hodos.core.graph.Span;
import dev.hodos.core.layer.FieldFact;
import dev.hodos.core.layer.TypeFamily;
import graphql.language.Definition;
import graphql.language.Document;
import graphql.language.EnumTypeDefinition;
import graphql.language.EnumValueDefinition;
import graphql.language.ImplementingTypeDefinition;
import graphql.language.InputObjectTypeDefinition;
import graphql.language.ListType;
import graphql.language.NonNullType;
import graphql.language.OperationTypeDefinition;
import graphql.language.SchemaDefinition;
import graphql.language.SourceLocation;
import graphql.language.TypeName;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeSet;

/** What a set of parsed schema files declares, extensions merged into the type they extend. */
final class Declared {

  private final Map<String, Type> types = new LinkedHashMap<>();
  private final Map<String, List<String>> enums = new LinkedHashMap<>();
  private final Set<String> roots = new TreeSet<>();

  Declared(SortedMap<String, Parsed> files) {
    files.forEach(this::read);
  }

  List<Type> types() {
    return List.copyOf(types.values());
  }

  boolean root(String name) {
    return roots.isEmpty()
        ? Set.of("Query", "Mutation", "Subscription").contains(name)
        : roots.contains(name);
  }

  FieldFact field(String table, Member member) {
    return new FieldFact(
        SdlLayer.LAYER,
        table,
        member.name(),
        family(member),
        member.nullable(),
        member.span(),
        member.list() ? List.of() : enums.getOrDefault(member.named(), List.of()));
  }

  private static Optional<TypeFamily> family(Member member) {
    if (member.list()) {
      return Optional.empty();
    }
    return switch (member.named()) {
      case "ID", "String" -> Optional.of(TypeFamily.TEXT);
      case "Int" -> Optional.of(TypeFamily.INTEGER);
      case "Float" -> Optional.of(TypeFamily.DECIMAL);
      case "Boolean" -> Optional.of(TypeFamily.BOOLEAN);
      case null, default -> Optional.empty();
    };
  }

  private void read(String file, Parsed parsed) {
    var definitions = parsed.document().getDefinitions();
    for (int at = 0; at < definitions.size(); at++) {
      int bound =
          at + 1 < definitions.size() ? line(definitions.get(at + 1)) : parsed.lines().size() + 1;
      definition(file, parsed, definitions.get(at), bound);
    }
  }

  private void definition(String file, Parsed parsed, Definition<?> definition, int bound) {
    switch (definition) {
      case SchemaDefinition schema -> roots(schema.getOperationTypeDefinitions());
      case EnumTypeDefinition type ->
          enums
              .computeIfAbsent(type.getName(), _ -> new ArrayList<>())
              .addAll(
                  type.getEnumValueDefinitions().stream()
                      .map(EnumValueDefinition::getName)
                      .toList());
      case ImplementingTypeDefinition<?> type ->
          merge(
              type.getName(),
              file,
              parsed,
              line(definition),
              bound,
              type.getFieldDefinitions().stream()
                  .map(each -> new Raw(each.getName(), each.getType(), line(each)))
                  .toList());
      case InputObjectTypeDefinition type ->
          merge(
              type.getName(),
              file,
              parsed,
              line(definition),
              bound,
              type.getInputValueDefinitions().stream()
                  .map(each -> new Raw(each.getName(), each.getType(), line(each)))
                  .toList());
      case null, default -> {}
    }
  }

  private void roots(List<OperationTypeDefinition> declared) {
    declared.forEach(each -> roots.add(each.getTypeName().getName()));
  }

  private void merge(
      String name, String file, Parsed parsed, int first, int bound, List<Raw> raws) {
    Type type =
        types.computeIfAbsent(
            name,
            _ ->
                new Type(name, new Span(file, first, parsed.end(first, bound)), new ArrayList<>()));
    for (int at = 0; at < raws.size(); at++) {
      Raw raw = raws.get(at);
      int next = at + 1 < raws.size() ? raws.get(at + 1).line() : bound;
      type.members().add(member(raw, new Span(file, raw.line(), parsed.end(raw.line(), next))));
    }
  }

  private static Member member(Raw raw, Span span) {
    graphql.language.Type<?> shape = raw.type();
    boolean nullable = !(shape instanceof NonNullType);
    if (shape instanceof NonNullType required) {
      shape = required.getType();
    }
    boolean list = shape instanceof ListType;
    while (shape instanceof ListType items) {
      shape = items.getType();
      if (shape instanceof NonNullType required) {
        shape = required.getType();
      }
    }
    return new Member(raw.name(), ((TypeName) shape).getName(), list, nullable, span);
  }

  private static int line(graphql.language.Node<?> node) {
    return Optional.ofNullable(node.getSourceLocation()).map(SourceLocation::getLine).orElse(1);
  }

  record Parsed(Document document, List<String> lines) {

    int end(int first, int bound) {
      int last = Math.min(bound - 1, lines.size());
      while (last > first && closing(lines.get(last - 1))) {
        last--;
      }
      return Math.max(first, last);
    }

    private static boolean closing(String line) {
      String text = line.strip();
      return text.isEmpty() || "}".equals(text) || text.startsWith("#");
    }
  }

  record Type(String name, Span span, List<Member> members) {}

  record Member(String name, String named, boolean list, boolean nullable, Span span) {}

  private record Raw(String name, graphql.language.Type<?> type, int line) {}
}
