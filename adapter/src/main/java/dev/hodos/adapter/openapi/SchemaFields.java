package dev.hodos.adapter.openapi;

import dev.hodos.core.graph.Span;
import dev.hodos.core.layer.FieldFact;
import dev.hodos.core.layer.TypeFamily;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.media.Schema;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

final class SchemaFields {

  private final String layer;

  SchemaFields(String layer) {
    this.layer = layer;
  }

  // swagger-models returns its schemas and properties as maps of the raw Schema.
  @SuppressWarnings("rawtypes")
  List<FieldFact> of(String file, String text, OpenAPI read) {
    Map<String, Integer> lines = new PropertyLines().of(text);
    List<FieldFact> fields = new ArrayList<>();
    Optional.ofNullable(read.getComponents())
        .map(Components::getSchemas)
        .ifPresent(schemas ->
            schemas.forEach((name, schema) -> properties(file, lines, name, schema, fields)));
    return fields;
  }

  // swagger-models returns its schemas and properties as maps of the raw Schema.
  @SuppressWarnings("rawtypes")
  private void properties(
      String file,
      Map<String, Integer> lines,
      String name,
      Schema<?> schema,
      List<FieldFact> fields) {
    List<String> required = Optional.ofNullable(schema.getRequired()).orElseGet(List::of);
    Optional.ofNullable(schema.getProperties())
        .ifPresent(properties ->
            properties.forEach((property, value) -> {
              int line = lines.getOrDefault(name + "." + property, 1);
              fields.add(
                  fact(
                      name,
                      property,
                      value,
                      required.contains(property),
                      new Span(file, line, line)));
            }));
  }

  private FieldFact fact(
      String schema, String property, Schema<?> value, boolean required, Span span) {
    Set<String> types = Optional.ofNullable(value.getTypes()).orElseGet(Set::of);
    Optional<String> type =
        Optional.ofNullable(value.getType())
            .or(() -> types.stream().filter(each -> !"null".equals(each)).findFirst());
    boolean nullable =
        !required || Boolean.TRUE.equals(value.getNullable()) || types.contains("null");
    List<String> values =
        Optional.ofNullable(value.getEnum()).orElseGet(List::of).stream()
            .filter(Objects::nonNull)
            .map(String::valueOf)
            .toList();
    return new FieldFact(
        layer,
        schema,
        property,
        type.flatMap(each -> family(each, Optional.ofNullable(value.getFormat()).orElse(""))),
        nullable,
        span,
        values);
  }

  private static Optional<TypeFamily> family(String type, String format) {
    return switch (type) {
      case "string" -> Optional.of(text(format));
      case "integer" -> Optional.of(TypeFamily.INTEGER);
      case "number" -> Optional.of(TypeFamily.DECIMAL);
      case "boolean" -> Optional.of(TypeFamily.BOOLEAN);
      case null, default -> Optional.empty();
    };
  }

  private static TypeFamily text(String format) {
    return switch (format) {
      case "date", "date-time", "time" -> TypeFamily.TEMPORAL;
      case "uuid" -> TypeFamily.UUID;
      case "binary", "byte" -> TypeFamily.BINARY;
      case null, default -> TypeFamily.TEXT;
    };
  }
}
