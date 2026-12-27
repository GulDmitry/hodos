package dev.hodos.rules;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.BodyDeclaration;
import com.github.javaparser.ast.body.CallableDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

final class TestSyntax {

  private final Path root = Path.of(System.getProperty("hodos.root"));
  private final List<Member> members;

  TestSyntax(List<String> sourceRoots) {
    JavaParser parser =
        new JavaParser(
            new ParserConfiguration()
                .setLanguageLevel(ParserConfiguration.LanguageLevel.JAVA_25)
                .setAttributeComments(false));
    members =
        sourceRoots.stream()
            .filter(sourceRoot -> !sourceRoot.endsWith("/src/main/java"))
            .sorted()
            .map(root::resolve)
            .flatMap(TestSyntax::javaFiles)
            .flatMap(file ->
                membersOf(root.relativize(file).toString().replace('\\', '/'), parse(parser, file)))
            .toList();
  }

  List<Member> members() {
    return members;
  }

  static Optional<Node> ancestor(Node node, Class<?> kind) {
    return Stream.iterate(
            node.getParentNode(),
            Optional::isPresent,
            parent -> parent.flatMap(Node::getParentNode))
        .flatMap(Optional::stream)
        .filter(kind::isInstance)
        .findFirst();
  }

  private static Stream<Member> membersOf(String file, CompilationUnit unit) {
    return unit.findAll(BodyDeclaration.class).stream()
        .filter(declaration ->
            declaration instanceof CallableDeclaration<?>
                || declaration instanceof FieldDeclaration)
        .filter(declaration -> ancestor(declaration, CallableDeclaration.class).isEmpty())
        .map(declaration -> new Member(file + "#" + name(declaration), declaration));
  }

  private static String name(BodyDeclaration<?> declaration) {
    String owner =
        ancestor(declaration, TypeDeclaration.class)
            .map(type -> ((TypeDeclaration<?>) type).getNameAsString())
            .orElse("");
    String member =
        declaration instanceof CallableDeclaration<?> callable
            ? callable.getNameAsString()
            : ((FieldDeclaration) declaration).getVariable(0).getNameAsString();
    return owner + "." + member;
  }

  private static Stream<Path> javaFiles(Path folder) {
    try (Stream<Path> files = Files.walk(folder)) {
      return files.filter(file -> file.toString().endsWith(".java")).sorted().toList().stream();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot list " + folder, e);
    }
  }

  private static CompilationUnit parse(JavaParser parser, Path file) {
    try {
      ParseResult<CompilationUnit> result = parser.parse(file);
      return result
          .getResult()
          .filter(_ -> result.isSuccessful())
          .orElseThrow(() ->
              new IllegalStateException("Cannot parse " + file + ": " + result.getProblems()));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  record Member(String place, BodyDeclaration<?> declaration) {}
}
