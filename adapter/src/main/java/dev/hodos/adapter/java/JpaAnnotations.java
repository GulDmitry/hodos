package dev.hodos.adapter.java;

import com.github.javaparser.ast.expr.AnnotationExpr;
import com.github.javaparser.ast.nodeTypes.NodeWithAnnotations;
import java.util.Optional;

final class JpaAnnotations {

  private JpaAnnotations() {}

  static boolean unmapped(AnnotationExpr annotation) {
    return switch (annotation.getName().getIdentifier()) {
      case "Transient",
          "OneToMany",
          "ManyToMany",
          "ManyToOne",
          "OneToOne",
          "Embedded",
          "EmbeddedId",
          "ElementCollection" ->
          true;
      case null, default -> false;
    };
  }

  static boolean requires(AnnotationExpr annotation) {
    return switch (annotation.getName().getIdentifier()) {
      case "Id", "NotNull", "NonNull" -> true;
      case "Column" -> value(annotation, "nullable").filter("false"::equals).isPresent();
      case "Basic" -> value(annotation, "optional").filter("false"::equals).isPresent();
      case null, default -> false;
    };
  }

  static boolean annotated(NodeWithAnnotations<?> node, String name) {
    return node.getAnnotations().stream()
        .anyMatch(annotation -> annotation.getName().getIdentifier().equals(name));
  }

  static Optional<String> single(NodeWithAnnotations<?> node, String annotation) {
    return node.getAnnotations().stream()
        .filter(each -> each.getName().getIdentifier().equals(annotation))
        .filter(AnnotationExpr::isSingleMemberAnnotationExpr)
        .map(each -> each.asSingleMemberAnnotationExpr().getMemberValue().toString())
        .findFirst();
  }

  static Optional<String> value(NodeWithAnnotations<?> node, String annotation, String key) {
    return node.getAnnotations().stream()
        .filter(each -> each.getName().getIdentifier().equals(annotation))
        .flatMap(each -> value(each, key).stream())
        .findFirst();
  }

  private static Optional<String> value(AnnotationExpr annotation, String key) {
    return annotation.isNormalAnnotationExpr()
        ? annotation.asNormalAnnotationExpr().getPairs().stream()
            .filter(pair -> pair.getNameAsString().equals(key))
            .map(pair ->
                pair.getValue().isStringLiteralExpr()
                    ? pair.getValue().asStringLiteralExpr().asString()
                    : pair.getValue().toString())
            .findFirst()
        : Optional.empty();
  }
}
