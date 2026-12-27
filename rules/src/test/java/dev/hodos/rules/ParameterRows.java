package dev.hodos.rules;

import com.github.javaparser.ast.body.BodyDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.expr.AnnotationExpr;
import com.github.javaparser.ast.expr.ArrayInitializerExpr;
import com.github.javaparser.ast.expr.CharLiteralExpr;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.MemberValuePair;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.NormalAnnotationExpr;
import com.github.javaparser.ast.expr.SingleMemberAnnotationExpr;
import com.github.javaparser.ast.expr.StringLiteralExpr;
import com.github.javaparser.ast.expr.TextBlockLiteralExpr;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

final class ParameterRows {

  private static final String VALUES =
      "strings|ints|longs|shorts|bytes|floats|doubles|chars|booleans|classes";

  private ParameterRows() {}

  static List<String> of(BodyDeclaration<?> declaration, AnnotationExpr annotation) {
    return switch (annotation.getName().getIdentifier()) {
      case "CsvSource" ->
          members(annotation, "value|textBlock").stream()
              .flatMap(rows -> csvRows(rows, delimiter(annotation)))
              .toList();
      case "ValueSource" -> members(annotation, VALUES).stream().map(Expression::toString).toList();
      case "MethodSource" -> providerRows(declaration, annotation);
      case null, default -> List.of();
    };
  }

  private static Stream<String> csvRows(Expression expression, String delimiter) {
    Stream<String> rows =
        expression instanceof TextBlockLiteralExpr block
            ? block.asString().lines().filter(row -> !row.strip().startsWith("#"))
            : Stream.of(
                expression instanceof StringLiteralExpr literal
                    ? literal.getValue()
                    : expression.toString());
    return rows.map(
            row -> row.strip().replaceAll("\\s*" + Pattern.quote(delimiter) + "\\s*", delimiter))
        .filter(row -> !row.isEmpty());
  }

  private static String delimiter(AnnotationExpr annotation) {
    return members(annotation, "delimiter|delimiterString").stream()
        .map(value ->
            value instanceof CharLiteralExpr character
                ? character.getValue()
                : value instanceof StringLiteralExpr literal ? literal.getValue() : ",")
        .findFirst()
        .orElse(",");
  }

  private static List<String> providerRows(
      BodyDeclaration<?> declaration, AnnotationExpr annotation) {
    List<String> named =
        members(annotation, "value").stream()
            .map(name -> name instanceof StringLiteralExpr literal ? literal.getValue() : "")
            .toList();
    List<String> providers =
        named.isEmpty() && declaration instanceof MethodDeclaration method
            ? List.of(method.getNameAsString())
            : named;
    return TestSyntax.ancestor(declaration, TypeDeclaration.class).stream()
        .flatMap(type -> type.findAll(MethodDeclaration.class).stream())
        .filter(provider -> providers.contains(provider.getNameAsString()))
        .flatMap(provider ->
            provider
                .findFirst(
                    MethodCallExpr.class,
                    call -> TestData.qualified(call).matches(TestData.COLLECTIONS))
                .stream())
        .flatMap(call -> call.getArguments().stream())
        .map(Expression::toString)
        .toList();
  }

  private static List<Expression> members(AnnotationExpr annotation, String names) {
    Stream<Expression> values =
        annotation instanceof SingleMemberAnnotationExpr single && "value".matches(names)
            ? Stream.of(single.getMemberValue())
            : annotation instanceof NormalAnnotationExpr normal
                ? normal.getPairs().stream()
                    .filter(pair -> pair.getNameAsString().matches(names))
                    .map(MemberValuePair::getValue)
                : Stream.of();
    return values
        .flatMap(value ->
            value instanceof ArrayInitializerExpr array
                ? array.getValues().stream()
                : Stream.of(value))
        .toList();
  }
}
