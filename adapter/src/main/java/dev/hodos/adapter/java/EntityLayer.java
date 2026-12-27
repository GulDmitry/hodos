package dev.hodos.adapter.java;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.EnumConstantDeclaration;
import com.github.javaparser.ast.body.EnumDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.VariableDeclarator;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.layer.FieldFact;
import dev.hodos.core.layer.TypeFamily;
import dev.hodos.core.port.LayerSource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.stream.Collectors;

public final class EntityLayer implements LayerSource {

  public static final String ID = "entities";

  private static final String LAYER = "entity";

  private final Set<NodeKind> kinds;
  private final Graph facts;
  private final Set<String> tables;

  public EntityLayer(SortedMap<String, String> sources) {
    JavaParser parser =
        new JavaParser(
            new ParserConfiguration().setLanguageLevel(ParserConfiguration.LanguageLevel.JAVA_25));
    Map<String, CompilationUnit> units = new HashMap<>();
    List<Diagnostic> diagnostics = new ArrayList<>();
    sources.forEach((file, text) ->
        read(parser, file, text, diagnostics).ifPresent(unit -> units.put(file, unit)));
    Map<String, List<String>> enums = new HashMap<>();
    units
        .values()
        .forEach(unit ->
            unit.findAll(EnumDeclaration.class)
                .forEach(declared ->
                    enums.put(
                        declared.getNameAsString(),
                        declared.getEntries().stream()
                            .map(EnumConstantDeclaration::getNameAsString)
                            .toList())));
    List<FieldFact> fields = new ArrayList<>();
    units.forEach((file, unit) ->
        unit.findAll(ClassOrInterfaceDeclaration.class).stream()
            .filter(type -> JpaAnnotations.annotated(type, "Entity"))
            .forEach(type -> entity(file, type, enums, fields)));
    kinds = sources.isEmpty() ? Set.of() : Set.of(NodeKind.FIELD);
    facts = new Graph(fields.stream().map(FieldFact::node).toList(), List.of(), diagnostics);
    tables = fields.stream().map(FieldFact::table).collect(Collectors.toUnmodifiableSet());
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
    return FieldFact.named(LAYER, tables, word);
  }

  private static Optional<CompilationUnit> read(
      JavaParser parser, String file, String text, List<Diagnostic> diagnostics) {
    ParseResult<CompilationUnit> parsed = parser.parse(text);
    Optional<CompilationUnit> unit = parsed.getResult().filter(_ -> parsed.isSuccessful());
    if (unit.isEmpty()) {
      int line =
          parsed.getProblems().stream()
              .flatMap(problem -> problem.getLocation().stream())
              .flatMap(location -> location.getBegin().getRange().stream())
              .map(range -> range.begin.line)
              .findFirst()
              .orElse(1);
      diagnostics.add(
          new Diagnostic(
              "parse-error",
              parsed.getProblems().stream()
                  .map(problem -> problem.getMessage().lines().findFirst().orElse(""))
                  .findFirst()
                  .orElse(""),
              List.of(new Span(file, line, line))));
    }
    return unit;
  }

  private static void entity(
      String file,
      ClassOrInterfaceDeclaration type,
      Map<String, List<String>> enums,
      List<FieldFact> fields) {
    String table =
        PhysicalNames.of(
            JpaAnnotations.value(type, "Table", "name")
                .or(() -> JpaAnnotations.value(type, "Entity", "name"))
                .orElse(type.getNameAsString()));
    type.getFields().stream()
        .filter(field -> !field.isStatic() && !field.isTransient())
        .filter(field -> field.getAnnotations().stream().noneMatch(JpaAnnotations::unmapped))
        .forEach(field ->
            field
                .getVariables()
                .forEach(variable -> fields.add(fact(file, table, field, variable, enums))));
  }

  private static FieldFact fact(
      String file,
      String table,
      FieldDeclaration field,
      VariableDeclarator variable,
      Map<String, List<String>> enums) {
    int line = variable.getBegin().map(position -> position.line).orElse(1);
    boolean required =
        variable.getType().isPrimitiveType()
            || field.getAnnotations().stream().anyMatch(JpaAnnotations::requires);
    String type = variable.getType().asString();
    List<String> values = enums.getOrDefault(type.substring(type.lastIndexOf('.') + 1), List.of());
    Optional<TypeFamily> family =
        values.isEmpty()
            ? JavaTypes.family(variable.getType())
            : Optional.of(
                JpaAnnotations.value(field, "Enumerated", "value")
                        .or(() -> JpaAnnotations.single(field, "Enumerated"))
                        .filter(storage -> storage.endsWith("STRING"))
                        .isPresent()
                    ? TypeFamily.TEXT
                    : TypeFamily.INTEGER);
    return new FieldFact(
        LAYER,
        table,
        PhysicalNames.of(
            JpaAnnotations.value(field, "Column", "name").orElse(variable.getNameAsString())),
        family,
        !required,
        new Span(file, line, line),
        values);
  }
}
