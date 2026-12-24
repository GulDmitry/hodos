package dev.hodos.rules;

import com.github.javaparser.ast.body.BodyDeclaration;
import com.github.javaparser.ast.expr.AnnotationExpr;
import com.github.javaparser.ast.expr.ArrayInitializerExpr;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.TextBlockLiteralExpr;
import java.util.List;
import java.util.stream.Stream;

final class TestData {

  static final String COLLECTIONS =
      "(java\\.util\\.(stream\\.)?)?((List|Set|Map|Stream)\\.of|Map\\.ofEntries|Arrays\\.asList)";

  private final TestSyntax syntax;

  TestData(TestSyntax syntax) {
    this.syntax = syntax;
  }

  List<Row> rows() {
    return syntax.members().stream()
        .flatMap(member ->
            member.declaration().getAnnotations().stream()
                .flatMap(annotation ->
                    ParameterRows.of(member.declaration(), annotation).stream()
                        .map(row ->
                            new Row(member.place(), annotation.getName().getIdentifier(), row))))
        .toList();
  }

  List<Literal> literals() {
    return syntax.members().stream()
        .flatMap(member ->
            Stream.of(
                    collections(member.declaration()),
                    arrays(member.declaration()),
                    textBlocks(member.declaration()),
                    sources(member.declaration()))
                .flatMap(sizes -> sizes.map(size -> size.at(member.place()))))
        .toList();
  }

  private static Stream<Size> collections(BodyDeclaration<?> declaration) {
    return declaration.findAll(MethodCallExpr.class).stream()
        .filter(call -> qualified(call).matches(COLLECTIONS))
        .map(call ->
            new Size(
                "elements",
                call.getArguments().size() / (qualified(call).endsWith("Map.of") ? 2 : 1)));
  }

  private static Stream<Size> arrays(BodyDeclaration<?> declaration) {
    return declaration.findAll(ArrayInitializerExpr.class).stream()
        .filter(array -> TestSyntax.ancestor(array, AnnotationExpr.class).isEmpty())
        .map(array -> new Size("elements", array.getValues().size()));
  }

  private static Stream<Size> textBlocks(BodyDeclaration<?> declaration) {
    return declaration.findAll(TextBlockLiteralExpr.class).stream()
        .filter(text -> TestSyntax.ancestor(text, AnnotationExpr.class).isEmpty())
        .map(text -> new Size("lines", (int) text.asString().lines().count()));
  }

  private static Stream<Size> sources(BodyDeclaration<?> declaration) {
    return declaration.getAnnotations().stream()
        .map(annotation -> ParameterRows.of(declaration, annotation).size())
        .filter(rows -> rows > 0)
        .map(rows -> new Size("rows", rows));
  }

  static String qualified(MethodCallExpr call) {
    return call.getScope().map(scope -> scope + ".").orElse("") + call.getNameAsString();
  }

  record Row(String place, String source, String row) {}

  record Literal(String place, String measure, int size) {}

  private record Size(String measure, int size) {
    Literal at(String place) {
      return new Literal(place, measure, size);
    }
  }
}
