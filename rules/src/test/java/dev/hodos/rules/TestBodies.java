package dev.hodos.rules;

import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.expr.SimpleName;
import com.github.javaparser.ast.expr.TypePatternExpr;
import com.github.javaparser.ast.stmt.BlockStmt;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

final class TestBodies {

  private static final String TESTS =
      "Test|ParameterizedTest|RepeatedTest|TestFactory|Property|Example";

  private final TestSyntax syntax;

  TestBodies(TestSyntax syntax) {
    this.syntax = syntax;
  }

  List<Body> bodies() {
    return syntax.members().stream()
        .filter(member -> member.declaration() instanceof MethodDeclaration)
        .filter(member ->
            member.declaration().getAnnotations().stream()
                .anyMatch(annotation -> annotation.getName().getIdentifier().matches(TESTS)))
        .map(member ->
            new Body(member.place(), normalised((MethodDeclaration) member.declaration())))
        .toList();
  }

  private static String normalised(MethodDeclaration method) {
    MethodDeclaration copy = method.clone();
    Map<String, String> renamed = new LinkedHashMap<>();
    Stream.of(
            copy.findAll(Parameter.class).stream().map(Parameter::getName),
            copy.findAll(VariableDeclarator.class).stream().map(VariableDeclarator::getName),
            copy.findAll(TypePatternExpr.class).stream().map(TypePatternExpr::getName))
        .flatMap(names -> names)
        .forEach(name -> renamed.putIfAbsent(name.getIdentifier(), "v" + renamed.size()));
    copy.findAll(SimpleName.class).stream()
        .filter(name -> renamed.containsKey(name.getIdentifier()))
        .filter(name -> name.getParentNode().filter(TestBodies::namesLocal).isPresent())
        .forEach(name -> name.setIdentifier(renamed.get(name.getIdentifier())));
    return copy.getParameters() + " " + copy.getBody().map(BlockStmt::toString).orElse("");
  }

  private static boolean namesLocal(Node parent) {
    return parent instanceof NameExpr
        || parent instanceof Parameter
        || parent instanceof VariableDeclarator
        || parent instanceof TypePatternExpr;
  }

  record Body(String place, String text) {}
}
