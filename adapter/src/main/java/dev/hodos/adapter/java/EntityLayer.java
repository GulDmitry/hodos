package dev.hodos.adapter.java;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.VariableDeclarator;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.layer.FieldFact;
import dev.hodos.core.port.LayerSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.stream.Collectors;

public final class EntityLayer implements LayerSource {

  private static final String LAYER = "entity";

  private final Set<NodeKind> kinds;
  private final Graph facts;
  private final Set<String> tables;

  public EntityLayer(SortedMap<String, String> sources) {
    JavaParser parser =
        new JavaParser(
            new ParserConfiguration().setLanguageLevel(ParserConfiguration.LanguageLevel.JAVA_25));
    List<FieldFact> fields = new ArrayList<>();
    List<Diagnostic> diagnostics = new ArrayList<>();
    sources.forEach((file, text) -> read(parser, file, text, fields, diagnostics));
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

  private static void read(
      JavaParser parser,
      String file,
      String text,
      List<FieldFact> fields,
      List<Diagnostic> diagnostics) {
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
      return;
    }
    unit.get().findAll(ClassOrInterfaceDeclaration.class).stream()
        .filter(type -> JpaAnnotations.annotated(type, "Entity"))
        .forEach(type -> entity(file, type, fields));
  }

  private static void entity(
      String file, ClassOrInterfaceDeclaration type, List<FieldFact> fields) {
    String table =
        JpaAnnotations.value(type, "Table", "name")
            .or(() -> JpaAnnotations.value(type, "Entity", "name"))
            .orElse(type.getNameAsString());
    type.getFields().stream()
        .filter(field -> !field.isStatic() && !field.isTransient())
        .filter(field -> field.getAnnotations().stream().noneMatch(JpaAnnotations::unmapped))
        .forEach(field ->
            field
                .getVariables()
                .forEach(variable -> fields.add(fact(file, table, field, variable))));
  }

  private static FieldFact fact(
      String file, String table, FieldDeclaration field, VariableDeclarator variable) {
    int line = variable.getBegin().map(position -> position.line).orElse(1);
    boolean required =
        variable.getType().isPrimitiveType()
            || field.getAnnotations().stream().anyMatch(JpaAnnotations::requires);
    return new FieldFact(
        LAYER,
        table,
        JpaAnnotations.value(field, "Column", "name").orElse(variable.getNameAsString()),
        JavaTypes.family(variable.getType()),
        !required,
        new Span(file, line, line));
  }
}
