package dev.hodos.adapter.java;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.BodyDeclaration;
import com.github.javaparser.ast.body.EnumDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.RecordDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.nodeTypes.NodeWithSimpleName;
import com.github.javaparser.printer.DefaultPrettyPrinter;
import com.github.javaparser.printer.configuration.DefaultConfigurationOption;
import com.github.javaparser.printer.configuration.DefaultPrinterConfiguration;
import com.github.javaparser.printer.configuration.DefaultPrinterConfiguration.ConfigOption;
import dev.hodos.core.graph.Span;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class JavaMembers {

  private final JavaParser parser =
      new JavaParser(
          new ParserConfiguration().setLanguageLevel(ParserConfiguration.LanguageLevel.JAVA_25));
  private final DefaultPrettyPrinter printer =
      new DefaultPrettyPrinter(
          new DefaultPrinterConfiguration()
              .removeOption(new DefaultConfigurationOption(ConfigOption.PRINT_COMMENTS))
              .removeOption(new DefaultConfigurationOption(ConfigOption.PRINT_JAVADOC)));
  private final Map<String, Optional<CompilationUnit>> units = new HashMap<>();

  Optional<Span> declaration(Span type, String text, String name, String member) {
    return type(type, text, name)
        .flatMap(declared -> named(declared, member).findFirst())
        .flatMap(Node::getRange)
        .map(range -> new Span(type.file(), range.begin.line, range.end.line));
  }

  Optional<String> text(Span type, String text, String name, Optional<String> member) {
    return type(type, text, name)
        .flatMap(declared ->
            member.isPresent()
                ? Optional.of(printed(named(declared, member.get())))
                    .filter(printed -> !printed.isEmpty())
                : Optional.of(signature(declared) + "\n" + printed(members(declared))));
  }

  private Optional<TypeDeclaration<?>> type(Span type, String text, String name) {
    return units
        .computeIfAbsent(type.file(), _ -> parser.parse(text).getResult())
        .flatMap(unit ->
            unit.findAll(TypeDeclaration.class).stream()
                .filter(each -> each.getNameAsString().equals(name))
                .filter(each ->
                    each.getRange().map(range -> range.begin.line).orElse(0) == type.firstLine())
                .<TypeDeclaration<?>>map(each -> each)
                .findFirst());
  }

  private String signature(TypeDeclaration<?> type) {
    TypeDeclaration<?> bare = type.clone();
    bare.getMembers().clear();
    if (bare instanceof EnumDeclaration constants) {
      constants.getEntries().clear();
    }
    return printer.print(bare);
  }

  private String printed(Stream<? extends Node> members) {
    return members.map(printer::print).sorted().collect(Collectors.joining("\n"));
  }

  private static Stream<Node> members(TypeDeclaration<?> type) {
    return Stream.concat(constants(type), type.getMembers().stream());
  }

  private static Stream<Node> named(TypeDeclaration<?> type, String member) {
    Stream<Node> components =
        type instanceof RecordDeclaration record
            ? record.getParameters().stream()
                .filter(each -> each.getNameAsString().equals(member))
                .map(Node.class::cast)
            : Stream.empty();
    return Stream.of(
            components,
            constants(type).filter(each -> names(each).contains(member)),
            type.getMembers().stream()
                .filter(each -> names(each).contains(member))
                .map(Node.class::cast))
        .flatMap(each -> each);
  }

  private static Stream<Node> constants(TypeDeclaration<?> type) {
    return type instanceof EnumDeclaration constants
        ? constants.getEntries().stream().map(Node.class::cast)
        : Stream.empty();
  }

  private static List<String> names(Node member) {
    if (member instanceof FieldDeclaration field) {
      return field.getVariables().stream().map(VariableDeclarator::getNameAsString).toList();
    }
    return member instanceof BodyDeclaration<?> && member instanceof NodeWithSimpleName<?> named
        ? List.of(named.getNameAsString())
        : List.of();
  }
}
